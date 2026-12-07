package org.firstinspires.ftc.teamcode.commands;

import org.firstinspires.ftc.teamcode.config.TuningConfig;
import org.firstinspires.ftc.teamcode.subsystems.DrivetrainSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.VisionSubsystem;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;

import java.util.Locale;

import dev.nextftc.core.commands.Command;
import dev.nextftc.ftc.ActiveOpMode;

/**
 * Fine-tunes the aim at the hive with the camera, after a rough IMU turn has already put
 * the hive in view.
 *
 * 1. Look: hold still and average the bearing to our upward CELL over a few camera frames
 *    (VISION_SETTLE_S).
 * 2. Correct: turn with the IMU to (heading now + bearing + AIM_TRIM_DEG). The camera is
 *    read once and the IMU does the turn, because camera frames arrive late and steering
 *    on them directly makes the robot wobble.
 * 3. Fallback: if the face isn't seen within VISION_TIMEOUT_S, finish without turning, so
 *    the robot shoots at the IMU heading instead of getting stuck.
 */
public class AimAtHiveCommand extends Command {

    private long startNs;
    private long lastFrameNs;
    private double bearingSum;
    private int frames;

    /** The IMU turn to the corrected heading, or null while still looking. */
    private TurnToHeadingCommand turn;
    private boolean gaveUp;
    private String status = "";

    public AimAtHiveCommand() {
        requires(DrivetrainSubsystem.INSTANCE);
        named("Aim At Hive");
    }

    @Override
    public void start() {
        startNs = System.nanoTime();
        lastFrameNs = Long.MIN_VALUE;
        status = "looking";
        bearingSum = 0.0;
        frames = 0;
        turn = null;
        gaveUp = false;
        DrivetrainSubsystem.INSTANCE.stop();
    }

    @Override
    public void update() {
        ActiveOpMode.telemetry().addData("Aim", status);
        if (turn != null) {
            turn.update();
            return;
        }

        // The rough turn has already settled, so the robot is still. Count each frame once.
        AprilTagClusterDetection target = VisionSubsystem.INSTANCE.getTarget();
        if (target != null && target.frameAcquisitionNanoTime > lastFrameNs) {
            lastFrameNs = target.frameAcquisitionNanoTime;
            bearingSum += VisionSubsystem.aimBearingDeg(target);
            frames++;
        }

        double elapsedS = (System.nanoTime() - startNs) / 1e9;
        if (frames > 0 && elapsedS >= TuningConfig.VISION_SETTLE_S) {
            double bearing = bearingSum / frames;
            double heading = Math.toDegrees(DrivetrainSubsystem.INSTANCE.getHeadingRadians());
            double aimHeading = heading + bearing + TuningConfig.AIM_TRIM_DEG;
            status = String.format(Locale.US, "bearing %.1f deg from %d frames, turning to %.1f deg",
                    bearing, frames, aimHeading);
            turn = new TurnToHeadingCommand(aimHeading);
            turn.start();
        } else if (frames == 0 && elapsedS >= TuningConfig.VISION_TIMEOUT_S) {
            status = "hive not seen, shooting at IMU heading";
            gaveUp = true;
        }
    }

    @Override
    public boolean isDone() {
        return gaveUp || (turn != null && turn.isDone());
    }

    @Override
    public void stop(boolean interrupted) {
        DrivetrainSubsystem.INSTANCE.stop();
    }
}
