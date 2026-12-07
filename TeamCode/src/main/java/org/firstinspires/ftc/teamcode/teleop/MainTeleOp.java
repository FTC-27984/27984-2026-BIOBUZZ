package org.firstinspires.ftc.teamcode.teleop;

import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.commands.MecanumDriveCommand;
import org.firstinspires.ftc.teamcode.subsystems.ShooterSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.DrivetrainSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.IndexerSubsystem;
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
                new SubsystemComponent(
                        DrivetrainSubsystem.INSTANCE,
                        ShooterSubsystem.INSTANCE,
                        IndexerSubsystem.INSTANCE,
                        IntakeSubsystem.INSTANCE
                )
        );
    }

    // Triggers are analog (0 to 1), so count one as pressed once it's past halfway.
    private static final double TRIGGER_THRESHOLD = 0.5;

    private boolean lastSpinTrigger = false;
    private boolean lastFeedTrigger = false;

    @Override
    public void onInit() {
        // Send telemetry to both the Driver Station and the Panels dashboard.
        telemetry = new JoinedTelemetry(PanelsTelemetry.INSTANCE.getFtcTelemetry(), telemetry);
    }

    @Override
    public void onWaitForStart() {
        // The SDK only sends its own telemetry by itself, not the joined one, so send it
        // here to see the robot's state before START.
        telemetry.update();
    }

    @Override
    public void onStartButtonPressed() {
        CommandManager.INSTANCE.scheduleCommand(new MecanumDriveCommand());
    }

    @Override
    public void onUpdate() {
        // Gamepad 1 only drives (see MecanumDriveCommand). Everything else is on gamepad 2.
        // Gamepad 2 d-pad: up toggles the intake, down reverses it.
        if (gamepad2.dpadUpWasPressed()) {
            CommandManager.INSTANCE.scheduleCommand(IntakeSubsystem.INSTANCE.toggle());
        }
        if (gamepad2.dpadDownWasPressed()) {
            CommandManager.INSTANCE.scheduleCommand(IntakeSubsystem.INSTANCE.reverse());
        }

        // Gamepad 2: hold right trigger to spin the flywheel, hold left trigger to feed.
        // The indexer only feeds once the flywheel is at speed.
        boolean spinTrigger = gamepad2.right_trigger > TRIGGER_THRESHOLD;
        if (spinTrigger && !lastSpinTrigger) {
            CommandManager.INSTANCE.scheduleCommand(ShooterSubsystem.INSTANCE.spinUp());
        } else if (!spinTrigger && lastSpinTrigger) {
            CommandManager.INSTANCE.scheduleCommand(ShooterSubsystem.INSTANCE.stop());
        }
        lastSpinTrigger = spinTrigger;

        boolean feedTrigger = gamepad2.left_trigger > TRIGGER_THRESHOLD;
        if (feedTrigger && !lastFeedTrigger) {
            CommandManager.INSTANCE.scheduleCommand(IndexerSubsystem.INSTANCE.startFeeding());
        } else if (!feedTrigger && lastFeedTrigger) {
            CommandManager.INSTANCE.scheduleCommand(IndexerSubsystem.INSTANCE.stopFeeding());
        }
        lastFeedTrigger = feedTrigger;

        // Send this loop's telemetry once every subsystem has added its lines.
        telemetry.update();
    }
}
