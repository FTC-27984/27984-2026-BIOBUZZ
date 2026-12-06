package org.firstinspires.ftc.teamcode.commands;

import org.firstinspires.ftc.teamcode.config.TuningConfig;
import org.firstinspires.ftc.teamcode.subsystems.DrivetrainSubsystem;

import dev.nextftc.core.commands.Command;

/**
 * Turns in place to an IMU heading (degrees, counterclockwise positive, zeroed at the
 * start of the OpMode). Proportional control with a minimum power so it doesn't stall
 * just short of the target.
 */
public class TurnToHeadingCommand extends Command {

    private final double targetDeg;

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
    public void update() {
        double error = headingError(targetDeg);
        double power = TuningConfig.AUTO_TURN_KP * Math.abs(error);
        power = Math.max(TuningConfig.AUTO_TURN_MIN_POWER, Math.min(TuningConfig.AUTO_TURN_MAX_POWER, power));
        // setDrivePowers turns clockwise for positive input, but heading grows counterclockwise.
        DrivetrainSubsystem.INSTANCE.setDrivePowers(0.0, 0.0, -Math.signum(error) * power);
    }

    @Override
    public boolean isDone() {
        return Math.abs(headingError(targetDeg)) < TuningConfig.AUTO_TURN_TOLERANCE_DEG;
    }

    @Override
    public void stop(boolean interrupted) {
        DrivetrainSubsystem.INSTANCE.stop();
    }
}
