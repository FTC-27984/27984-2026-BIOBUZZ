package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;

import dev.nextftc.core.components.BindingsComponent;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.ftc.Gamepads;
import dev.nextftc.ftc.ActiveOpMode;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;

/*
Controls:
dpad up to toggle on and off
dpad down to reverse intake
 */

@TeleOp(name = "Intake TeleOp")
public class IntakeTeleOp extends NextFTCOpMode {

    public IntakeTeleOp() {
        addComponents(
                BulkReadComponent.INSTANCE,
                BindingsComponent.INSTANCE,
                new SubsystemComponent(IntakeSubsystem.INSTANCE)
        );
    }

    @Override
    public void onStartButtonPressed() {
        // Gamepad 2, same as Main TeleOp. D-pad up: on/off
        Gamepads.gamepad2().dpadUp()
                .whenBecomesTrue(IntakeSubsystem.INSTANCE.toggle());

        // D-pad down: change direction (stays "on" if it was on)
        Gamepads.gamepad2().dpadDown()
                .whenBecomesTrue(IntakeSubsystem.INSTANCE.reverse());
    }

    @Override
    public void onUpdate() {
        // Nothing else in this OpMode calls update(), so the data added in
        // IntakeSubsystem.periodic() never gets sent without this.
        ActiveOpMode.telemetry().update();
    }
}
