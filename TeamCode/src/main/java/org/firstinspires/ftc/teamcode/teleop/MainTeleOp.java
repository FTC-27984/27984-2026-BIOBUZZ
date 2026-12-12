package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.commands.MecanumDriveCommand;
import org.firstinspires.ftc.teamcode.subsystems.ShooterSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.DrivetrainSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;

import dev.nextftc.core.commands.CommandManager;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;

/*
Full robot: drivetrain, intake and shooter in one OpMode.
Controls:
Gamepad 1 (driver):
  left stick to drive and strafe, right stick X to turn (robot-centric)
Gamepad 2 (operator):
  dpad up to run the intake in, press again to stop
  dpad down to run the intake out, press again to stop
  hold right trigger to spin the flywheel (kicks back briefly first), release to stop
  B to reset the shot counter
 */

@TeleOp(name = "Main TeleOp")
public class MainTeleOp extends NextFTCOpMode {

    public MainTeleOp() {
        addComponents(
                BulkReadComponent.INSTANCE,
                new SubsystemComponent(
                        DrivetrainSubsystem.INSTANCE,
                        ShooterSubsystem.INSTANCE,
                        IntakeSubsystem.INSTANCE
                )
        );
    }

    // Triggers are analog (0 to 1), so count one as pressed once it's past halfway.
    private static final double TRIGGER_THRESHOLD = 0.5;

    private boolean lastSpinTrigger = false;

    @Override
    public void onWaitForStart() {
        // Send telemetry during INIT too, to see the robot's state before START.
        telemetry.update();
    }

    @Override
    public void onStartButtonPressed() {
        CommandManager.INSTANCE.scheduleCommand(new MecanumDriveCommand());
    }

    @Override
    public void onUpdate() {
        // Gamepad 1 only drives (see MecanumDriveCommand). Everything else is on gamepad 2.
        // Gamepad 2 d-pad: up runs the intake in, down runs it out. Press again to stop.
        if (gamepad2.dpadUpWasPressed()) {
            CommandManager.INSTANCE.scheduleCommand(IntakeSubsystem.INSTANCE.toggleIn());
        }
        if (gamepad2.dpadDownWasPressed()) {
            CommandManager.INSTANCE.scheduleCommand(IntakeSubsystem.INSTANCE.toggleOut());
        }

        // Gamepad 2: hold right trigger to spin the flywheel. It runs backwards briefly first
        // to push pollen off the wheel. The intake feeds pieces into it.
        boolean spinTrigger = gamepad2.right_trigger > TRIGGER_THRESHOLD;
        if (spinTrigger && !lastSpinTrigger) {
            CommandManager.INSTANCE.scheduleCommand(ShooterSubsystem.INSTANCE.spinUpWithKickback());
        } else if (!spinTrigger && lastSpinTrigger) {
            CommandManager.INSTANCE.scheduleCommand(ShooterSubsystem.INSTANCE.stop());
        }
        lastSpinTrigger = spinTrigger;

        // Gamepad 2 B: start the shot counter over.
        if (gamepad2.bWasPressed()) {
            ShooterSubsystem.INSTANCE.resetShotCount();
        }

        // Send this loop's telemetry once every subsystem has added its lines.
        telemetry.update();
    }
}
