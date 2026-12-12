package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.ShooterSubsystem;

import dev.nextftc.core.commands.CommandManager;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;

/*
Shooter only, for testing and tuning the flywheel on its own.
Controls (gamepad 2, same as Main TeleOp):
hold right trigger to spin the flywheel (kicks back briefly first), release to stop
A to toggle the flywheel on/off (no need to hold the trigger while tuning)
B to reset the shot counter
 */

@TeleOp(name = "Shooter TeleOp")
public class ShooterTeleOp extends NextFTCOpMode {

    public ShooterTeleOp() {
        addComponents(
                BulkReadComponent.INSTANCE,
                new SubsystemComponent(ShooterSubsystem.INSTANCE)
        );
    }

    // Triggers are analog (0 to 1), so count one as pressed once it's past halfway.
    private static final double TRIGGER_THRESHOLD = 0.5;

    private boolean lastSpinTrigger = false;

    @Override
    public void onWaitForStart() {
        telemetry.update();
    }

    @Override
    public void onUpdate() {
        boolean spinTrigger = gamepad2.right_trigger > TRIGGER_THRESHOLD;
        if (spinTrigger && !lastSpinTrigger) {
            CommandManager.INSTANCE.scheduleCommand(ShooterSubsystem.INSTANCE.spinUpWithKickback());
        } else if (!spinTrigger && lastSpinTrigger) {
            CommandManager.INSTANCE.scheduleCommand(ShooterSubsystem.INSTANCE.stop());
        }
        lastSpinTrigger = spinTrigger;

        if (gamepad2.aWasPressed()) {
            CommandManager.INSTANCE.scheduleCommand(ShooterSubsystem.INSTANCE.toggle());
        }
        if (gamepad2.bWasPressed()) {
            ShooterSubsystem.INSTANCE.resetShotCount();
        }

        // Send this loop's telemetry once the shooter has added its lines.
        telemetry.update();
    }
}
