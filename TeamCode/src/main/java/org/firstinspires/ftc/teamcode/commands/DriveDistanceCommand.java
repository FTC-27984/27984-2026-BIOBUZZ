package org.firstinspires.ftc.teamcode.commands;

import org.firstinspires.ftc.teamcode.config.TuningConfig;
import org.firstinspires.ftc.teamcode.subsystems.DrivetrainSubsystem;

import dev.nextftc.core.commands.Command;

/**
 * Drives a robot-relative distance using the drive motor encoders, while the IMU holds
 * a fixed heading. Forward and strafe can be combined for a diagonal move.
 *
 * Without odometry pods, wheel slip shows up as distance error, so keep moves short and
 * powers moderate, and slow down near the end (the proportional term does that).
 */
public class DriveDistanceCommand extends Command {

    private final double forwardIn;
    private final double strafeIn;
    private final double headingDeg;
    private final boolean holdHeading;

    /**
     * @param forwardIn  inches forward (negative = backward)
     * @param strafeIn   inches right (negative = left)
     * @param headingDeg IMU heading to hold while driving
     */
    public DriveDistanceCommand(double forwardIn, double strafeIn, double headingDeg) {
        this(forwardIn, strafeIn, headingDeg, true);
    }

    /**
     * Drives on the encoders only, without the IMU: no heading correction, so the robot
     * goes wherever its wheels point.
     *
     * @param forwardIn inches forward (negative = backward)
     * @param strafeIn  inches right (negative = left)
     */
    public DriveDistanceCommand(double forwardIn, double strafeIn) {
        this(forwardIn, strafeIn, 0.0, false);
    }

    private DriveDistanceCommand(double forwardIn, double strafeIn, double headingDeg, boolean holdHeading) {
        this.forwardIn = forwardIn;
        this.strafeIn = strafeIn;
        this.headingDeg = headingDeg;
        this.holdHeading = holdHeading;
        requires(DrivetrainSubsystem.INSTANCE);
        named("Drive " + forwardIn + " in fwd, " + strafeIn + " in right");
    }

    private static double axisPower(double error) {
        if (Math.abs(error) < TuningConfig.AUTO_DRIVE_TOLERANCE_IN) return 0.0;
        double power = TuningConfig.AUTO_DRIVE_KP * Math.abs(error);
        power = Math.max(TuningConfig.AUTO_DRIVE_MIN_POWER, Math.min(TuningConfig.AUTO_DRIVE_MAX_POWER, power));
        return Math.signum(error) * power;
    }

    @Override
    public void start() {
        DrivetrainSubsystem.INSTANCE.resetDriveEncoders();
    }

    @Override
    public void update() {
        DrivetrainSubsystem dt = DrivetrainSubsystem.INSTANCE;
        double forward = axisPower(forwardIn - dt.getForwardInches());
        double strafe = axisPower(strafeIn - dt.getStrafeInches());
        // Positive turn input is clockwise; heading error is counterclockwise-positive.
        double turn = holdHeading
                ? -TuningConfig.AUTO_HEADING_KP * TurnToHeadingCommand.headingError(headingDeg)
                : 0.0;
        dt.setDrivePowers(forward, strafe, turn);
    }

    @Override
    public boolean isDone() {
        DrivetrainSubsystem dt = DrivetrainSubsystem.INSTANCE;
        return Math.abs(forwardIn - dt.getForwardInches()) < TuningConfig.AUTO_DRIVE_TOLERANCE_IN
                && Math.abs(strafeIn - dt.getStrafeInches()) < TuningConfig.AUTO_DRIVE_TOLERANCE_IN;
    }

    @Override
    public void stop(boolean interrupted) {
        DrivetrainSubsystem.INSTANCE.stop();
    }
}
