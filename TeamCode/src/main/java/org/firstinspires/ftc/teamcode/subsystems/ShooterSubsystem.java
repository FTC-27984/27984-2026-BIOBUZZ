package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.config.TuningConfig;
import org.firstinspires.ftc.teamcode.utils.SpeedController;

import dev.nextftc.core.commands.Command;
import dev.nextftc.core.commands.utility.InstantCommand;
import dev.nextftc.core.commands.utility.LambdaCommand;
import dev.nextftc.core.subsystems.Subsystem;
import dev.nextftc.ftc.ActiveOpMode;
import dev.nextftc.hardware.impl.MotorEx;

/**
 * Flywheel shooter: one motor spins a stack of compliant wheels that launch game
 * pieces up the curved hood. The intake feeds pieces into the wheels, so this
 * subsystem only has to get the flywheel to speed and hold it there.
 *
 * Speed is held with a velocity PID plus kF/kS feedforward, so the wheel recovers
 * after each shot instead of sagging the way open-loop power would. Power is scaled by
 * battery voltage, so the same gains give the same speed on a fresh or tired battery.
 */
public class ShooterSubsystem implements Subsystem {

    public static final ShooterSubsystem INSTANCE = new ShooterSubsystem();

    private final MotorEx flywheel = new MotorEx("shooter");

    private final SpeedController controller = new SpeedController();

    // Battery voltage is read at most every VOLTAGE_READ_INTERVAL_NS, since each read is a
    // separate hub transaction that slows the loop.
    private static final long VOLTAGE_READ_INTERVAL_NS = 250_000_000L;
    private VoltageSensor voltageSensor;
    private double batteryVoltage = 12.0;
    private long lastVoltageReadNs = 0;

    /** Goal speed in encoder ticks per second. 0 means the flywheel is off. */
    private double targetVelocity = 0.0;

    // Shot counting: each piece that goes through briefly drags the wheel speed down.
    // A shot is counted when the speed falls SHOOTER_SHOT_DROP_TPS below target after
    // having been at speed, and the counter re-arms once the wheel is back at speed.
    private int shotCount = 0;
    private boolean shotArmed = false;

    // Kickback: before spinning up from a stop in TeleOp, the wheel runs backwards briefly
    // to push pollen resting against it back down, so nothing goes out before it's at speed.
    // System.nanoTime() until which the wheel runs backwards; 0 when not kicking back.
    private long reverseUntilNs = 0;
    // Skip the kickback if the wheel is still coasting faster than this (ticks/s), so it
    // doesn't slam a spinning flywheel into reverse.
    private static final double KICKBACK_MAX_START_TPS = 200.0;

    private ShooterSubsystem() {
    }

    // Copied every loop so gains edited live on the Panels dashboard take effect right away.
    // Only the gains change; the controller keeps its integral and filter state.
    private void updateGains() {
        SpeedController.Gains gains = controller.gains;
        gains.kF = TuningConfig.SHOOTER_KF;
        gains.kS = TuningConfig.SHOOTER_KS;
        gains.kP = TuningConfig.SHOOTER_KP;
        gains.kD = TuningConfig.SHOOTER_KD;
        gains.kI = TuningConfig.SHOOTER_KI;
        gains.maxIntegralPower = TuningConfig.SHOOTER_MAX_INTEGRAL_POWER;
        gains.velocityAlpha = TuningConfig.SHOOTER_VELOCITY_FILTER;
    }

    private void updateBatteryVoltage() {
        long now = System.nanoTime();
        if (voltageSensor != null && now - lastVoltageReadNs >= VOLTAGE_READ_INTERVAL_NS) {
            double reading = voltageSensor.getVoltage();
            // The hub reports 0 for a moment after connecting; ignore nonsense readings.
            if (reading > 6.0) {
                batteryVoltage = reading;
            }
            lastVoltageReadNs = now;
        }
    }

    @Override
    public void initialize() {
        // FLOAT so the wheel coasts down when turned off. BRAKE would shock the
        // gearbox and wheels by stopping a spinning flywheel too quickly.
        flywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        // Set outright: reverse() flips the current direction, which would toggle the
        // flywheel on every INIT because this singleton keeps its motor between OpModes.
        flywheel.setDirection(TuningConfig.SHOOTER_REVERSED ? -1 : 1);
        targetVelocity = 0.0;
        shotCount = 0;
        shotArmed = false;
        reverseUntilNs = 0;
        controller.reset();
        voltageSensor = ActiveOpMode.hardwareMap().voltageSensor.iterator().next();
        lastVoltageReadNs = 0;
        flywheel.setPower(0.0);
    }

    @Override
    public void periodic() {
        // Follow the tuned target live while running, so changing SHOOTER_TARGET_VELOCITY in
        // Panels takes effect without letting go of the trigger (which would stop the wheel).
        if (isRunning()) {
            targetVelocity = TuningConfig.SHOOTER_TARGET_VELOCITY;
        }

        double velocity = flywheel.getVelocity();
        updateBatteryVoltage();

        if (targetVelocity == 0.0) {
            // Off: cut power outright instead of letting the PID drive the wheel backwards.
            flywheel.setPower(0.0);
            controller.reset();
        } else if (isKickingBack()) {
            flywheel.setPower(-Math.abs(TuningConfig.SHOOTER_KICKBACK_POWER));
            // Start the controller fresh once the kickback ends.
            controller.reset();
        } else {
            updateGains();
            double voltageScale = TuningConfig.SHOOTER_VOLTAGE_COMPENSATION
                    ? TuningConfig.SHOOTER_NOMINAL_VOLTAGE / batteryVoltage
                    : 1.0;
            // Power stays in [0, 1]: the wheel coasts down instead of being driven backwards.
            double power = controller.calculate(targetVelocity, velocity, voltageScale, 0.0, 1.0);
            flywheel.setPower(power);
        }

        if (!isRunning() || isKickingBack()) {
            // Disarm while off, so spinning back up from a stop isn't counted as a shot.
            shotArmed = false;
        } else if (isAtSpeed()) {
            shotArmed = true;
        } else if (shotArmed
                && velocity < targetVelocity - TuningConfig.SHOOTER_SHOT_DROP_TPS) {
            shotCount++;
            shotArmed = false;
        }

        ActiveOpMode.telemetry().addData("Shooter target (tps)", targetVelocity);
        ActiveOpMode.telemetry().addData("Shooter velocity (tps)", velocity);
        ActiveOpMode.telemetry().addData("Shooter power", flywheel.getPower());
        ActiveOpMode.telemetry().addData("Battery (V)", batteryVoltage);
        ActiveOpMode.telemetry().addData("Shooter at speed", isAtSpeed());
        ActiveOpMode.telemetry().addData("Shooter kickback", isKickingBack());
        ActiveOpMode.telemetry().addData("Shots counted", shotCount);
    }

    /** Pieces shot since the last resetShotCount(), estimated from flywheel speed drops. */
    public int getShotCount() {
        return shotCount;
    }

    public void resetShotCount() {
        shotCount = 0;
    }

    public boolean isRunning() {
        return targetVelocity != 0.0;
    }

    /** True once the flywheel is within tolerance of its target, i.e. it is safe to feed a piece. */
    public boolean isAtSpeed() {
        return isRunning() && !isKickingBack()
                && Math.abs(flywheel.getVelocity() - targetVelocity) < TuningConfig.SHOOTER_VELOCITY_TOLERANCE;
    }

    /** Sets the target speed and finishes right away. The flywheel keeps spinning until stopped. */
    public Command spinUp() {
        return new InstantCommand(() -> targetVelocity = TuningConfig.SHOOTER_TARGET_VELOCITY)
                .requires(this)
                .named("Spin Up Shooter");
    }

    /** True while the wheel is briefly running backwards before a spin-up. */
    public boolean isKickingBack() {
        return reverseUntilNs != 0 && System.nanoTime() < reverseUntilNs;
    }

    /**
     * Like spinUp(), but if the wheel is stopped it first runs backwards for
     * SHOOTER_KICKBACK_SECONDS to push pollen off the wheel, then spins up to target.
     */
    public Command spinUpWithKickback() {
        return new InstantCommand(() -> {
            boolean stopped = !isRunning()
                    && Math.abs(flywheel.getVelocity()) < KICKBACK_MAX_START_TPS;
            if (stopped && TuningConfig.SHOOTER_KICKBACK_SECONDS > 0) {
                reverseUntilNs = System.nanoTime()
                        + (long) (TuningConfig.SHOOTER_KICKBACK_SECONDS * 1e9);
            }
            targetVelocity = TuningConfig.SHOOTER_TARGET_VELOCITY;
        })
                .requires(this)
                .named("Spin Up Shooter With Kickback");
    }

    /** Sets the target speed and waits until the flywheel reaches it. Use this in autos before feeding. */
    public Command spinUpAndWait() {
        return new LambdaCommand()
                .setStart(() -> targetVelocity = TuningConfig.SHOOTER_TARGET_VELOCITY)
                .setIsDone(this::isAtSpeed)
                .requires(this)
                .named("Spin Up Shooter And Wait");
    }

    public Command stop() {
        return new InstantCommand(() -> {
            targetVelocity = 0.0;
            reverseUntilNs = 0;
        })
                .requires(this)
                .named("Stop Shooter");
    }

    /** Turns the shooter on if it is off, and off if it is on. */
    public Command toggle() {
        return new InstantCommand(() -> targetVelocity =
                isRunning() ? 0.0 : TuningConfig.SHOOTER_TARGET_VELOCITY)
                .requires(this)
                .named("Toggle Shooter");
    }
}
