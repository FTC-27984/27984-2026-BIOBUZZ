package org.firstinspires.ftc.teamcode.auto;

import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;

import org.firstinspires.ftc.teamcode.commands.AimAtHiveCommand;
import org.firstinspires.ftc.teamcode.commands.DriveDistanceCommand;
import org.firstinspires.ftc.teamcode.commands.TurnToHeadingCommand;
import org.firstinspires.ftc.teamcode.config.TuningConfig;
import org.firstinspires.ftc.teamcode.subsystems.DrivetrainSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.IndexerSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.ShooterSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.VisionSubsystem;

import dev.nextftc.core.commands.CommandManager;
import dev.nextftc.core.commands.delays.Delay;
import dev.nextftc.core.commands.delays.WaitUntil;
import dev.nextftc.core.commands.groups.ParallelGroup;
import dev.nextftc.core.commands.groups.SequentialGroup;
import dev.nextftc.core.commands.utility.InstantCommand;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;

/**
 * Shoot the 4 preloaded pollen, then park in the loading zone (LEAVE 3 + PARK 5, plus
 * 20 if the hive tips).
 *
 * Setup (G304 in the Competition Manual): robot centered on tile C1 (red) with its back
 * against the audience wall, or D6 (blue) against the rear wall, facing the hive. It must
 * stay fully inside its column; the C/D seam is the edge of each alliance's side. The IMU
 * heading is zeroed at start, so squaring the robot on the wall makes the aim repeatable.
 *
 * Park route: our loading zone (red A5 / blue F2) is on the far side of the hive, so the
 * robot steps off the wall (LEAVE), strafes left out of the hive's columns, drives up to
 * the zone's row, then strafes left into it (PARK). The field is point-symmetric, so the
 * route is the same robot-relative moves for both alliances.
 *
 * Aiming: a rough IMU turn puts the hive in view, then the camera reads the AprilTags
 * under our alliance's upward-facing CELL and the robot turns to point at its opening. If the
 * camera doesn't see it in time, the robot shoots at the IMU heading.
 *
 * The camera needs to know which alliance's face to aim at, so there's one OpMode per
 * alliance: ShootParkRedAuto and ShootParkBlueAuto. Pick the right one on the Driver
 * Station before the match; nobody touches the controllers during auto.
 *
 * Every distance and angle is a placeholder in TuningConfig (AUTO_*); tune them live
 * from Panels on a practice field.
 */
public abstract class ShootParkAuto extends NextFTCOpMode {

    private final boolean redAlliance;

    protected ShootParkAuto(boolean redAlliance) {
        this.redAlliance = redAlliance;
        addComponents(
                BulkReadComponent.INSTANCE,
                new SubsystemComponent(
                        DrivetrainSubsystem.INSTANCE,
                        ShooterSubsystem.INSTANCE,
                        IndexerSubsystem.INSTANCE,
                        VisionSubsystem.INSTANCE
                )
        );
    }

    @Override
    public void onInit() {
        VisionSubsystem.INSTANCE.setRedAlliance(redAlliance);
        // Send telemetry to both the Driver Station and the Panels dashboard.
        telemetry = new JoinedTelemetry(PanelsTelemetry.INSTANCE.getFtcTelemetry(), telemetry);
    }

    @Override
    public void onWaitForStart() {
        // Show the camera's view of the hive while waiting, to check it before the match.
        telemetry.update();
    }

    @Override
    public void onUpdate() {
        // Send this loop's telemetry once every subsystem has added its lines.
        telemetry.update();
    }

    @Override
    public void onStartButtonPressed() {
        DrivetrainSubsystem.INSTANCE.resetYaw();

        CommandManager.INSTANCE.scheduleCommand(new SequentialGroup(
                // Optional wait so we don't collide with an alliance partner.
                new Delay(TuningConfig.AUTO_START_DELAY_S),
                // Spin up the flywheel while turning toward the hive.
                new ParallelGroup(
                        ShooterSubsystem.INSTANCE.spinUpAndWait().endAfter(TuningConfig.AUTO_SPIN_UP_TIMEOUT_S),
                        new TurnToHeadingCommand(TuningConfig.AUTO_AIM_HEADING_DEG).endAfter(2.0)
                ),
                // Fine-tune the aim on the hive's AprilTags. Ends on its own if the camera
                // can't see them; the time limit is a backup.
                new AimAtHiveCommand().endAfter(TuningConfig.VISION_TIMEOUT_S + 2.5),
                // Feed all four. The indexer only lets pieces through while the flywheel is
                // at speed, so it pauses on its own while the wheel recovers between shots.
                // Stop once every shot is counted, with a time limit as a backup.
                new InstantCommand(ShooterSubsystem.INSTANCE::resetShotCount),
                IndexerSubsystem.INSTANCE.startFeeding(),
                new WaitUntil(() -> ShooterSubsystem.INSTANCE.getShotCount() >= TuningConfig.AUTO_SHOT_COUNT)
                        .endAfter(TuningConfig.AUTO_FEED_SECONDS),
                IndexerSubsystem.INSTANCE.stopFeeding(),
                ShooterSubsystem.INSTANCE.stop(),
                // Square back up and step off the wall (LEAVE).
                new TurnToHeadingCommand(0.0).endAfter(2.0),
                new DriveDistanceCommand(TuningConfig.AUTO_OFF_WALL_IN, 0.0, 0.0).endAfter(2.0),
                // Go around the hive to the loading zone (PARK). Worst case the whole auto
                // takes about 25 s, so keep AUTO_START_DELAY_S under ~5 s.
                new DriveDistanceCommand(0.0, TuningConfig.AUTO_STRAFE_CLEAR_HIVE_IN, 0.0).endAfter(3.0),
                new DriveDistanceCommand(TuningConfig.AUTO_FORWARD_TO_ZONE_IN, 0.0, 0.0).endAfter(6.0),
                new DriveDistanceCommand(0.0, TuningConfig.AUTO_STRAFE_INTO_ZONE_IN, 0.0).endAfter(3.0)
        ));
    }
}
