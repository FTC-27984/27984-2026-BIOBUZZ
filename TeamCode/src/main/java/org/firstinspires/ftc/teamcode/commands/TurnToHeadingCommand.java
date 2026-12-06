package org.firstinspires.ftc.teamcode.commands;

import org.firstinspires.ftc.teamcode.config.TuningConfig;
import org.firstinspires.ftc.teamcode.subsystems.DrivetrainSubsystem;

import dev.nextftc.core.commands.Command;

/**
 * Turns in place to an IMU heading (degrees, counterclockwise positive, zeroed at the
 * start of the OpMode). Proportional control with a minimum power so it doesn't stall
 * just short of the target.
 *
 * It only finishes once the heading has stayed within tolerance for AUTO_TURN_SETTLE_S,
 * so the robot can't coast past the target right after the command ends.
 */
public class TurnToHeadingCommand extends Command {

    private final double targetDeg;

    /** System.nanoTime() when the heading last entered tolerance, or -1 if it's outside. */
    private long inToleranceSinceNs = -1;

    public TurnToHeadingCommand(double targetDeg) {
        this.targetDeg = targetDeg;
        requires(DrivetrainSubsystem.INSTANCE);
        named("Turn To " + targetDeg + " deg");
    }

    /** Smallest signed angle from the current heading to target, in -180..180. */
    static double headingError(double targetDeg) {
        double current = Math.toDegrees(DrivetrainSubsystem.INSTANCE.getHeadingRadians());
        double error = targetDeg - current;
        while (error > 180) error -= 360;
        while (error < -180) error += 360;
        return error;
    }

    @Override
    public void start() {
        inToleranceSinceNs = -1;
    }

    @Override
    public void update() {
        double error = headingError(targetDeg);
        double power = TuningConfig.AUTO_TURN_KP * Math.abs(error);
        power = Math.max(TuningConfig.AUTO_TURN_MIN_POWER, Math.min(TuningConfig.AUTO_TURN_MAX_POWER, power));
        // setDrivePowers turns clockwise for positive input, but heading grows counterclockwise.
        DrivetrainSubsystem.INSTANCE.setDrivePowers(0.0, 0.0, -Math.signum(error) * power);
    }

    @Override
    public boolean isDone() {
        if (Math.abs(headingError(targetDeg)) >= TuningConfig.AUTO_TURN_TOLERANCE_DEG) {
            inToleranceSinceNs = -1;
            return false;
        }
        long now = System.nanoTime();
        if (inToleranceSinceNs < 0) inToleranceSinceNs = now;
        return (now - inToleranceSinceNs) / 1e9 >= TuningConfig.AUTO_TURN_SETTLE_S;
    }

    @Override
    public void stop(boolean interrupted) {
        DrivetrainSubsystem.INSTANCE.stop();
    }
}
