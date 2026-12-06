package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.commands.MecanumDriveCommand;
import org.firstinspires.ftc.teamcode.components.LogoStreamComponent;
import org.firstinspires.ftc.teamcode.subsystems.ShooterSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.DrivetrainSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;

import dev.nextftc.core.commands.CommandManager;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;

@TeleOp(name = "Main TeleOp")
public class MainTeleOp extends NextFTCOpMode {

    public MainTeleOp() {
        addComponents(
                BulkReadComponent.INSTANCE,
                LogoStreamComponent.INSTANCE,
                new SubsystemComponent(
                        DrivetrainSubsystem.INSTANCE,
                        ShooterSubsystem.INSTANCE,
                        IntakeSubsystem.INSTANCE
                )
        );
    }

    @Override
    public void onStartButtonPressed() {
        CommandManager.INSTANCE.scheduleCommand(new MecanumDriveCommand());
    }

    @Override
    public void onUpdate() {
        if (gamepad1.dpadUpWasPressed()) {
            CommandManager.INSTANCE.scheduleCommand(IntakeSubsystem.INSTANCE.toggle());
        }
        if (gamepad1.dpadDownWasPressed()) {
            CommandManager.INSTANCE.scheduleCommand(IntakeSubsystem.INSTANCE.reverse());
        }

        // Gamepad 2: A toggles the flywheel on/off, B always stops it.
        if (gamepad2.aWasPressed()) {
            CommandManager.INSTANCE.scheduleCommand(ShooterSubsystem.INSTANCE.toggle());
        }
        if (gamepad2.bWasPressed()) {
            CommandManager.INSTANCE.scheduleCommand(ShooterSubsystem.INSTANCE.stop());
        }
    }
}
