package org.firstinspires.ftc.teamcode.commands;

import org.firstinspires.ftc.teamcode.subsystems.DrivetrainSubsystem;

import dev.nextftc.core.commands.Command;
import dev.nextftc.ftc.ActiveOpMode;

/**
 * Continuously drives the mecanum drivetrain from gamepad1 sticks, robot-centric:
 * stick forward always drives the way the robot's front is facing. Scheduled once in
 * onStartButtonPressed() and runs for the whole teleop period (never finishes).
 *
 * The field-centric version (stick forward = away from the driver, using the IMU) is
 * kept for future seasons at github.com/FTC-27984/mecanum-field-centric.
 */
public class MecanumDriveCommand extends Command {

    public MecanumDriveCommand() {
        requires(DrivetrainSubsystem.INSTANCE);
        setInterruptible(true);
    }

    @Override
    public boolean isDone() {
        return false;
    }

    @Override
    public void update() {
        double forward = -ActiveOpMode.gamepad1().left_stick_y; // stick up is negative
        double strafe = ActiveOpMode.gamepad1().left_stick_x;
        double turn = ActiveOpMode.gamepad1().right_stick_x;
        DrivetrainSubsystem.INSTANCE.setDrivePowers(forward, strafe, turn);
    }

    @Override
    public void stop(boolean interrupted) {
        DrivetrainSubsystem.INSTANCE.stop();
    }
}
