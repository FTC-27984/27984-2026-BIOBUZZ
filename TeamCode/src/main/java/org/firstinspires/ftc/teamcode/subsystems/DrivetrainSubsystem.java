package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.config.TuningConfig;

import dev.nextftc.core.subsystems.Subsystem;
import dev.nextftc.ftc.ActiveOpMode;
import dev.nextftc.hardware.controllable.Controllable;
import dev.nextftc.hardware.impl.MotorEx;
import dev.nextftc.hardware.impl.VoltageCompensatingMotor;

/**
 * Standard 4-wheel mecanum drivetrain (Studica motors). Config names must match the
 * Driver Station robot configuration: frontLeft, frontRight, backLeft, backRight, and
 * "imu" for the Control Hub's built-in IMU (used for heading only - no odometry pods).
 *
 * Owns hardware + mixing only. Per-loop drive policy (reading gamepad1) lives in
 * MecanumDriveCommand, not here - periodic() is telemetry-only per NextFTC convention.
 */
public class DrivetrainSubsystem implements Subsystem {

    public static final DrivetrainSubsystem INSTANCE = new DrivetrainSubsystem();

    private final MotorEx frontLeftMotor = new MotorEx("frontLeft");
    private final MotorEx frontRightMotor = new MotorEx("frontRight");
    private final MotorEx backLeftMotor = new MotorEx("backLeft");
    private final MotorEx backRightMotor = new MotorEx("backRight");

    // Wrapped so commanded power is scaled to compensate for battery voltage sag, which
    // keeps driving feel and auto speeds consistent as the battery drains.
    private Controllable frontLeft;
    private Controllable frontRight;
    private Controllable backLeft;
    private Controllable backRight;

    private IMU imu;
    // IMU isn't covered by bulk reads, so heading is read once per loop in periodic()
    // and cached rather than queried separately by telemetry and the drive command.
    private double headingRadians = 0.0;

    // Encoder readings at the last resetDriveEncoders(), so distances are relative to that.
    private double flBase, frBase, blBase, brBase;

    private DrivetrainSubsystem() {
    }

    @Override
    public void initialize() {
        // Right side reversed so positive power drives all wheels forward.
        // Confirm against physical mounting once wired.
        // Set directions outright: MotorEx.reverse() flips the current direction, and this
        // singleton keeps its motors between OpModes, so calling reverse() on every INIT
        // would flip the right side back to forward on every other run.
        frontLeftMotor.setDirection(1);
        backLeftMotor.setDirection(1);
        frontRightMotor.setDirection(-1);
        backRightMotor.setDirection(-1);

        frontLeftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        frontLeft = new VoltageCompensatingMotor(frontLeftMotor);
        frontRight = new VoltageCompensatingMotor(frontRightMotor);
        backLeft = new VoltageCompensatingMotor(backLeftMotor);
        backRight = new VoltageCompensatingMotor(backRightMotor);
        // MotorEx skips a write that's within 0.01 of the last power it sent, and this
        // singleton keeps those values between OpModes. Writing 0 resets them, so the
        // first command of this OpMode always reaches the motors.
        stop();
        // The encoder zero point is also kept between OpModes. Start every OpMode at 0.
        resetDriveEncoders();

        imu =ActiveOpMode.hardwareMap().get(IMU.class, "imu");
        // MUST match how the Control/Expansion Hub is physically mounted on the robot -
        // these are placeholders (see TuningConfig) and will give wrong heading if unset.
        RevHubOrientationOnRobot orientation = new RevHubOrientationOnRobot(
                TuningConfig.HUB_LOGO_FACING_DIRECTION,
                TuningConfig.HUB_USB_FACING_DIRECTION);
        imu.initialize(new IMU.Parameters(orientation));
    }

    @Override
    public void periodic() {
        headingRadians = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);

        ActiveOpMode.telemetry().addData("FL power", frontLeft.getPower());
        ActiveOpMode.telemetry().addData("FR power", frontRight.getPower());
        ActiveOpMode.telemetry().addData("BL power", backLeft.getPower());
        ActiveOpMode.telemetry().addData("BR power", backRight.getPower());
        ActiveOpMode.telemetry().addData("Heading (deg)", Math.toDegrees(getHeadingRadians()));
        ActiveOpMode.telemetry().addData("Forward ticks", forwardTicks());
        ActiveOpMode.telemetry().addData("Strafe ticks", strafeTicks());
        ActiveOpMode.telemetry().addData("Forward (in)", getForwardInches());
        ActiveOpMode.telemetry().addData("Strafe (in)", getStrafeInches());
    }

    /** Robot heading in radians, counterclockwise positive, as of this loop's periodic(). */
    public double getHeadingRadians() {
        return headingRadians;
    }

    /** Zeroes heading to the robot's current orientation. */
    public void resetYaw() {
        imu.resetYaw();
        headingRadians = 0.0;
    }

    /**
     * Mixes joystick-style inputs into wheel powers and writes them to the motors.
     *
     * @param forward -1.0 (backward) to 1.0 (forward)
     * @param strafe  -1.0 (left) to 1.0 (right)
     * @param turn    -1.0 (counterclockwise) to 1.0 (clockwise)
     */
    public void setDrivePowers(double forward, double strafe, double turn) {
        strafe *= TuningConfig.STRAFE_MULTIPLIER;

        double fl = forward + strafe + turn;
        double fr = forward - strafe - turn;
        double bl = forward - strafe + turn;
        double br = forward + strafe - turn;

        double max = Math.max(1.0, Math.max(Math.max(Math.abs(fl), Math.abs(fr)), Math.max(Math.abs(bl), Math.abs(br))));

        double speed = TuningConfig.DRIVE_SPEED_MULTIPLIER;
        frontLeft.setPower((fl / max) * speed);
        frontRight.setPower((fr / max) * speed);
        backLeft.setPower((bl / max) * speed);
        backRight.setPower((br / max) * speed);
    }

    public void stop() {
        setDrivePowers(0.0, 0.0, 0.0);
    }

    /** Makes the current wheel positions the zero point for getForwardInches/getStrafeInches. */
    public void resetDriveEncoders() {
        flBase = frontLeftMotor.getCurrentPosition();
        frBase = frontRightMotor.getCurrentPosition();
        blBase = backLeftMotor.getCurrentPosition();
        brBase = backRightMotor.getCurrentPosition();
    }

    private double rightSign() {
        return TuningConfig.FLIP_RIGHT_ENCODERS ? -1.0 : 1.0;
    }

    // Inverse of the mixing in setDrivePowers: fl = f + s, fr = f - s, bl = f - s, br = f + s.
    // Returns {forward, strafe} in ticks since the last resetDriveEncoders().
    private double[] driveTicks() {
        double fl = frontLeftMotor.getCurrentPosition() - flBase;
        double fr = rightSign() * (frontRightMotor.getCurrentPosition() - frBase);
        double bl = backLeftMotor.getCurrentPosition() - blBase;
        double br = rightSign() * (backRightMotor.getCurrentPosition() - brBase);
        return new double[] {(fl + fr + bl + br) / 4.0, (fl - fr - bl + br) / 4.0};
    }

    private double forwardTicks() {
        return driveTicks()[0];
    }

    private double strafeTicks() {
        return driveTicks()[1];
    }

    /** Inches driven forward (negative = backward) since the last resetDriveEncoders(). */
    public double getForwardInches() {
        return forwardTicks() / TuningConfig.DRIVE_TICKS_PER_INCH;
    }

    /** Inches strafed right (negative = left) since the last resetDriveEncoders(). */
    public double getStrafeInches() {
        return strafeTicks() / TuningConfig.STRAFE_TICKS_PER_INCH;
    }
}
