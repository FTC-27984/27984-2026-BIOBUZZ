package org.firstinspires.ftc.teamcode.subsystems;

import android.util.Size;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.hardware.camera.controls.ExposureControl;
import org.firstinspires.ftc.robotcore.external.hardware.camera.controls.GainControl;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.config.TuningConfig;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagGameDatabase;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;
import java.util.concurrent.TimeUnit;

import dev.nextftc.core.subsystems.Subsystem;
import dev.nextftc.ftc.ActiveOpMode;

/**
 * Logitech C270 webcam that reads the AprilTags under the hive, used only to fine-tune
 * the aim before shooting. Driving and parking stay on the drive encoders and IMU.
 *
 * Each CELL has a row of four tags on its bottom face, facing down at the tiles
 * (Competition Manual 9.9). The FTC SDK treats each row as one "cluster" and reports a
 * single pose for the center of that CELL's opening, from whichever of its tags are
 * visible, so seeing one or two of the four still aims at the middle of the opening.
 * The SDK names say which side of the field the CELL is on, not whether it's scorable:
 *   RED SCORING   = tags 30-33 (red CELL on the side opposite the audience)
 *   RED AUDIENCE  = tags 34-37 (red CELL on the audience side)
 *   BLUE AUDIENCE = tags 38-41     BLUE SCORING = tags 42-45
 * Each HIVE tips, so which of our two CELLS faces up changes during the match (at the
 * start it's RED AUDIENCE and BLUE SCORING). The target is whichever of our alliance's
 * CELLS is upright in the image (|roll| < 90 deg), the scorable one; this is the
 * method FIRST's AprilTag Clusters tech tip recommends.
 *
 * The tags are 30 to 50 in. above the tiles and face down, so the camera has to be tilted
 * up (VISION_CAMERA_PITCH_DEG). Mount it on the robot's centerline, facing the same way
 * as the shooter. If it has to sit off-center, set VISION_CAMERA_OFFSET_RIGHT_IN.
 */
public class VisionSubsystem implements Subsystem {

    public static final VisionSubsystem INSTANCE = new VisionSubsystem();

    /** Name of the webcam in the Driver Station robot configuration. */
    private static final String WEBCAM_NAME = "Webcam 1";

    private VisionPortal portal;
    private AprilTagProcessor aprilTag;

    private boolean redAlliance = true;

    /** The camera settings last sent to the camera, so they're only resent when changed. */
    private double appliedExposureMs = Double.NaN;
    private int appliedGain = Integer.MIN_VALUE;
    private double appliedDecimation = Double.NaN;

    /** Latest sighting of our alliance's scorable CELL, or null if it isn't in view. */
    private AprilTagClusterDetection target;

    private VisionSubsystem() {
    }

    @Override
    public void initialize() {
        target = null;
        appliedExposureMs = Double.NaN;
        appliedGain = Integer.MIN_VALUE;
        appliedDecimation = Double.NaN;

        aprilTag = new AprilTagProcessor.Builder()
                .setTagLibrary(AprilTagGameDatabase.getBioBuzzTagLibrary())
                .setOutputUnits(DistanceUnit.INCH, AngleUnit.DEGREES)
                .build();

        // 640x480 because the SDK has a built-in lens calibration for the C270 at this size.
        // The SDK closes the portal automatically when the OpMode stops.
        portal = new VisionPortal.Builder()
                .setCamera(ActiveOpMode.hardwareMap().get(WebcamName.class, WEBCAM_NAME))
                .setCameraResolution(new Size(640, 480))
                .addProcessor(aprilTag)
                .build();
    }

    @Override
    public void periodic() {
        applySettingsIfChanged();

        target = null;
        List<AprilTagDetection> detections = aprilTag.getDetections();
        String alliancePrefix = redAlliance ? "RED" : "BLUE";
        for (AprilTagDetection detection : detections) {
            if (!(detection instanceof AprilTagClusterDetection)) continue;
            AprilTagClusterDetection cluster = (AprilTagClusterDetection) detection;
            if (cluster.ftcPose == null) continue;

            boolean scorable = isScorable(cluster);
            if (scorable && cluster.metadata.name.startsWith(alliancePrefix)
                    && (target == null || cluster.percentClusterFound > target.percentClusterFound)) {
                target = cluster;
            }

            // Every CELL in view, so you can check from the start tile what the camera sees.
            ActiveOpMode.telemetry().addData("Hive " + cluster.metadata.name,
                    "%s, %d%% of tags, bearing %.1f deg, roll %.0f deg",
                    scorable ? "UP" : "down", cluster.percentClusterFound,
                    aimBearingDeg(cluster), cluster.ftcPose.roll);
        }

        ActiveOpMode.telemetry().addData("Vision alliance", redAlliance ? "RED" : "BLUE");
        ActiveOpMode.telemetry().addData("Vision camera", portal.getCameraState());
        ActiveOpMode.telemetry().addData("Vision target seen", target != null);
    }

    /** Chooses which alliance's CELLS to aim at. */
    public void setRedAlliance(boolean red) {
        redAlliance = red;
    }

    /**
     * The latest sighting of our scorable CELL, or null if it isn't in view right now. Its
     * frameAcquisitionNanoTime tells callers whether it's a new frame.
     */
    public AprilTagClusterDetection getTarget() {
        return target;
    }

    /**
     * True if the CELL is upright in the image, meaning it's the one facing up (scorable).
     * The downward CELL's tags appear upside down (|roll| near 180).
     */
    public static boolean isScorable(AprilTagClusterDetection detection) {
        return Math.abs(detection.ftcPose.roll) < 90.0;
    }

    /**
     * How far the shooter has to turn to point at the center of this CELL's opening, in
     * degrees, counterclockwise (left) positive like the IMU heading.
     *
     * The SDK's own ftcPose.bearing is measured in the camera's frame, which is wrong for a
     * camera tilted up: for a target ~35 deg above level it reads about 20% too small (e.g.
     * 9.3 deg instead of 11.3). So this works from x/y/z instead, rotating out the tilt and
     * correcting for a camera that isn't on the robot's centerline.
     */
    public static double aimBearingDeg(AprilTagClusterDetection detection) {
        // ftcPose, in the camera's frame: x is right, y is along the lens axis, z is up in
        // the image. Undo the upward tilt to get the distance straight ahead along the floor.
        double tilt = Math.toRadians(TuningConfig.VISION_CAMERA_PITCH_DEG);
        double forward = detection.ftcPose.y * Math.cos(tilt) - detection.ftcPose.z * Math.sin(tilt);
        double rightOfShooter = detection.ftcPose.x + TuningConfig.VISION_CAMERA_OFFSET_RIGHT_IN;
        return Math.toDegrees(Math.atan2(-rightOfShooter, forward));
    }

    /**
     * Sends exposure, gain and decimation to the camera when they change, so they can be
     * tuned live from Panels. Exposure and gain can only be set once the camera is streaming.
     */
    private void applySettingsIfChanged() {
        if (TuningConfig.VISION_DECIMATION != appliedDecimation) {
            aprilTag.setDecimation((float) TuningConfig.VISION_DECIMATION);
            appliedDecimation = TuningConfig.VISION_DECIMATION;
        }

        if (portal.getCameraState() != VisionPortal.CameraState.STREAMING) return;
        if (TuningConfig.VISION_EXPOSURE_MS == appliedExposureMs
                && TuningConfig.VISION_GAIN == appliedGain) return;

        ExposureControl exposure = portal.getCameraControl(ExposureControl.class);
        GainControl gain = portal.getCameraControl(GainControl.class);
        if (TuningConfig.VISION_EXPOSURE_MS <= 0) {
            // 0 or less hands exposure back to the camera's automatic mode.
            exposure.setMode(ExposureControl.Mode.Auto);
        } else {
            if (exposure.getMode() != ExposureControl.Mode.Manual) {
                exposure.setMode(ExposureControl.Mode.Manual);
            }
            exposure.setExposure((long) TuningConfig.VISION_EXPOSURE_MS, TimeUnit.MILLISECONDS);
            if (gain != null) {
                gain.setGain(Math.max(gain.getMinGain(),
                        Math.min(gain.getMaxGain(), TuningConfig.VISION_GAIN)));
            }
        }
        appliedExposureMs = TuningConfig.VISION_EXPOSURE_MS;
        appliedGain = TuningConfig.VISION_GAIN;
    }
}
