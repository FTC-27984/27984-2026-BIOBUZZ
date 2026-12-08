package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.commands.MecanumDriveCommand;
import org.firstinspires.ftc.teamcode.subsystems.DrivetrainSubsystem;

import dev.nextftc.core.commands.CommandManager;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;

/**
 * Drivetrain-only teleop for testing and tuning the mecanum drive and IMU heading,
 * without the shooter. Controls are the same as MainTeleOp: gamepad1 sticks drive
 * robot-centric (left stick drives and strafes, right stick X turns).
 */
@TeleOp(name = "Drivetrain TeleOp")
public class DrivetrainTeleOp extends NextFTCOpMode {

    public DrivetrainTeleOp() {
        addComponents(
                BulkReadComponent.INSTANCE,
                new SubsystemComponent(DrivetrainSubsystem.INSTANCE)
        );
    }

    @Override
    public void onWaitForStart() {
        // Show encoder readings during INIT, so drive distance can be measured by pushing
        // the robot by hand without pressing START (where a bumped stick would drive it).
        zeroEncodersOnA();
        telemetry.update();
    }

    @Override
    public void onStartButtonPressed() {
        CommandManager.INSTANCE.scheduleCommand(new MecanumDriveCommand());
    }

    @Override
    public void onUpdate() {
        zeroEncodersOnA();
        // Send this loop's telemetry once every subsystem has added its lines.
        telemetry.update();
    }

    // Gamepad 1 A: make the robot's current spot the zero for Forward/Strafe ticks and inches.
    private void zeroEncodersOnA() {
        if (gamepad1.a) {
            DrivetrainSubsystem.INSTANCE.resetDriveEncoders();
        }
    }
}
