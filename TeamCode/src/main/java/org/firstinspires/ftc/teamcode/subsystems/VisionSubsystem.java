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
 * Each face of the hive has a row of four tags. The FTC SDK treats each row as one
 * "cluster" and solves a single pose for the center of that face from whichever of
 * its tags are visible, so seeing only one or two of the four still aims at the middle:
 *   RED SCORING   = tags 30-33     RED AUDIENCE  = tags 34-37
 *   BLUE AUDIENCE = tags 38-41     BLUE SCORING  = tags 42-45
 * The robot aims at its own alliance's SCORING face.
 *
 * Mount the camera on the robot's centerline, facing the same way as the shooter. If it
 * has to sit off-center, set VISION_CAMERA_OFFSET_RIGHT_IN.
 */
public class VisionSubsystem implements Subsystem {

    public static final VisionSubsystem INSTANCE = new VisionSubsystem();

    /** Name of the webcam in the Driver Station robot configuration. */
    private static final String WEBCAM_NAME = "Webcam 1";
    private static final String RED_SCORING = "RED SCORING";
    private static final String BLUE_SCORING = "BLUE SCORING";

    private VisionPortal portal;
    private AprilTagProcessor aprilTag;

    private boolean redAlliance = true;

    /** The camera settings last sent to the camera, so they're only resent when changed. */
    private double appliedExposureMs = Double.NaN;
    private int appliedGain = Integer.MIN_VALUE;
    private double appliedDecimation = Double.NaN;

    /** Latest sighting of our alliance's scoring face, or null if it hasn't been seen. */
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
        String wanted = redAlliance ? RED_SCORING : BLUE_SCORING;
        for (AprilTagDetection detection : detections) {
            if (!(detection instanceof AprilTagClusterDetection)) continue;
            AprilTagClusterDetection cluster = (AprilTagClusterDetection) detection;
            if (cluster.ftcPose == null) continue;
            if (wanted.equals(cluster.metadata.name)) target = cluster;

            // Every hive face in view, so you can check from the start tile which faces show.
            ActiveOpMode.telemetry().addData("Hive " + cluster.metadata.name,
                    "%d%% of tags, bearing %.1f deg, range %.0f in",
                    cluster.percentClusterFound, aimBearingDeg(cluster), cluster.ftcPose.range);
        }

        ActiveOpMode.telemetry().addData("Vision alliance", redAlliance ? "RED" : "BLUE");
        ActiveOpMode.telemetry().addData("Vision camera", portal.getCameraState());
        ActiveOpMode.telemetry().addData("Vision target seen", target != null);
    }

    /** Chooses which alliance's scoring face to aim at. */
    public void setRedAlliance(boolean red) {
        redAlliance = red;
    }

    /**
     * The latest sighting of our scoring face, or null if it isn't in view right now. Its
     * frameAcquisitionNanoTime tells callers whether it's a new frame.
     */
    public AprilTagClusterDetection getTarget() {
        return target;
    }

    /**
     * How far the shooter has to turn to point at the center of this hive face, in degrees,
     * counterclockwise (left) positive like the IMU heading. Corrects for a camera that
     * isn't on the robot's centerline.
     */
    public static double aimBearingDeg(AprilTagClusterDetection detection) {
        // ftcPose: x is inches to the right of the camera, y is inches straight ahead.
        double rightOfShooter = detection.ftcPose.x + TuningConfig.VISION_CAMERA_OFFSET_RIGHT_IN;
        return Math.toDegrees(Math.atan2(-rightOfShooter, detection.ftcPose.y));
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
