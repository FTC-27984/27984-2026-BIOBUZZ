package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.config.TuningConfig;

import dev.nextftc.control.ControlSystem;
import dev.nextftc.control.KineticState;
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
 * Speed is held with a velocity PID plus kV/kS feedforward, so the wheel recovers
 * after each shot instead of sagging the way open-loop power would.
 */
public class ShooterSubsystem implements Subsystem {

    public static final ShooterSubsystem INSTANCE = new ShooterSubsystem();

    private final MotorEx flywheel = new MotorEx("shooter");

    private ControlSystem controller = buildController();

    /** Goal speed in encoder ticks per second. 0 means the flywheel is off. */
    private double targetVelocity = 0.0;

    // Shot counting: each piece that goes through briefly drags the wheel speed down.
    // A shot is counted when the speed falls SHOOTER_SHOT_DROP_TPS below target after
    // having been at speed, and the counter re-arms once the wheel is back at speed.
    private int shotCount = 0;
    private boolean shotArmed = false;

    private ShooterSubsystem() {
    }

    // Rebuilt every loop so gains edited live on the Panels dashboard take effect right away.
    private static ControlSystem buildController() {
        return ControlSystem.builder()
                .velPid(TuningConfig.SHOOTER_KP, TuningConfig.SHOOTER_KI, TuningConfig.SHOOTER_KD)
                .basicFF(TuningConfig.SHOOTER_KV, 0.0, TuningConfig.SHOOTER_KS)
                .build();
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

        if (targetVelocity == 0.0) {
            // Off: cut power outright instead of letting the PID drive the wheel backwards.
            flywheel.setPower(0.0);
        } else {
            controller = buildController();
            controller.setGoal(new KineticState(0.0, targetVelocity));
            double power = controller.calculate(new KineticState(0.0, velocity));
            flywheel.setPower(Math.max(0.0, Math.min(1.0, power)));
        }

        if (!isRunning()) {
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
        ActiveOpMode.telemetry().addData("Shooter at speed", isAtSpeed());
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
        return isRunning()
                && Math.abs(flywheel.getVelocity() - targetVelocity) < TuningConfig.SHOOTER_VELOCITY_TOLERANCE;
    }

    /** Sets the target speed and finishes right away. The flywheel keeps spinning until stopped. */
    public Command spinUp() {
        return new InstantCommand(() -> targetVelocity = TuningConfig.SHOOTER_TARGET_VELOCITY)
                .requires(this)
                .named("Spin Up Shooter");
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
        return new InstantCommand(() -> targetVelocity = 0.0)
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
