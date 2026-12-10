package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.commands.DriveDistanceCommand;
import org.firstinspires.ftc.teamcode.config.TuningConfig;
import org.firstinspires.ftc.teamcode.subsystems.DrivetrainSubsystem;

import dev.nextftc.core.commands.CommandManager;
import dev.nextftc.core.commands.delays.Delay;
import dev.nextftc.core.commands.groups.SequentialGroup;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;

/**
 * Backup auto: drive straight forward off the wall for LEAVE (3 points). Use it when
 * Shoot + Park can't run, e.g. the shooter or camera is down.
 *
 * Setup: robot squared against the alliance wall, facing into the field, with a clear
 * path ahead. Works from either alliance. The distance is AUTO_LEAVE_FORWARD_IN in
 * TuningConfig.
 *
 * It doesn't use the IMU to hold heading, so it goes wherever the robot is pointed at
 * the start. Square it on the wall.
 */
@Autonomous(name = "Drive Forward", preselectTeleOp = "Main TeleOp")
public class DriveForwardAuto extends NextFTCOpMode {

    public DriveForwardAuto() {
        addComponents(
                BulkReadComponent.INSTANCE,
                new SubsystemComponent(DrivetrainSubsystem.INSTANCE)
        );
    }

    @Override
    public void onWaitForStart() {
        // Send telemetry during INIT too, to see the robot's state before START.
        telemetry.update();
    }

    @Override
    public void onUpdate() {
        telemetry.update();
    }

    @Override
    public void onStartButtonPressed() {
        CommandManager.INSTANCE.scheduleCommand(new SequentialGroup(
                // Optional wait so we don't collide with an alliance partner.
                new Delay(TuningConfig.AUTO_START_DELAY_S),
                // Drive forward on the encoders only. No IMU heading correction.
                new DriveDistanceCommand(TuningConfig.AUTO_LEAVE_FORWARD_IN, 0.0).endAfter(5.0)
        ));
    }
}
