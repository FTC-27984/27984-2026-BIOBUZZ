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
dpad up to run the intake in, press again to stop
dpad down to run the intake out, press again to stop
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
        // Gamepad 2, same as Main TeleOp. D-pad up: intake in (press again to stop)
        Gamepads.gamepad2().dpadUp()
                .whenBecomesTrue(IntakeSubsystem.INSTANCE.toggleIn());

        // D-pad down: intake out (press again to stop)
        Gamepads.gamepad2().dpadDown()
                .whenBecomesTrue(IntakeSubsystem.INSTANCE.toggleOut());
    }

    @Override
    public void onUpdate() {
        // Nothing else in this OpMode calls update(), so the data added in
        // IntakeSubsystem.periodic() never gets sent without this.
        ActiveOpMode.telemetry().update();
    }
}
