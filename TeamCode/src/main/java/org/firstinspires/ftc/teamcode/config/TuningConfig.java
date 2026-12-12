package org.firstinspires.ftc.teamcode.config;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;

/**
 * Live-tunable constants, editable from the Panels dashboard (192.168.43.1:8001)
 * without redeploying code. Placeholder values only until tuned against real hardware.
 */
@Configurable
public class TuningConfig {

    // Drivetrain
    public static double DRIVE_SPEED_MULTIPLIER = 1.0;
    // Mecanum wheels strafe slower than they drive forward; scales strafe up so diagonal
    // stick inputs and auto strafes go the intended direction. Typically ~1.1.
    public static double STRAFE_MULTIPLIER = 1.1;

    // Which way the Control/Expansion Hub is physically mounted on the robot - the
    // built-in IMU needs this to report correct heading. Not Panels-editable (enum
    // constants, not primitives); set these directly to match your hub's mounting.
    public static RevHubOrientationOnRobot.LogoFacingDirection HUB_LOGO_FACING_DIRECTION =
            RevHubOrientationOnRobot.LogoFacingDirection.UP;
    public static RevHubOrientationOnRobot.UsbFacingDirection HUB_USB_FACING_DIRECTION =
            RevHubOrientationOnRobot.UsbFacingDirection.LEFT;

    // Shooter - single-motor flywheel. Velocities are encoder ticks per second.
    // Motor: REV HD Hex on an UltraPlanetary gearbox at 1:1 (no cartridges), which has a
    // free speed of 6000 RPM and 28 ticks/rev, so it tops out near 2800 tps and kF starts at
    // about 1/2800. Under load it will run a bit slower, so keep the target below ~2500.
    // Spec: 12V, 0.4A no-load, 8.5A stall, 0.105 Nm stall torque, 15W max output.
    // No-load draw is ~5% of stall, so if the wheel undershoots at low speeds try kS ~0.05.
    // Placeholders. Tuning order: kF, kS, kP, kD, kI (see docs/SHOOTER.md).
    public static double SHOOTER_TARGET_VELOCITY = 2000.0;
    public static double SHOOTER_VELOCITY_TOLERANCE = 50.0;
    // Feedforward: power per tps of target, at 12 V.
    public static double SHOOTER_KF = 0.00036;
    // Static friction: power added whenever the wheel is commanded to spin.
    public static double SHOOTER_KS = 0.0;
    public static double SHOOTER_KP = 0.0005;
    public static double SHOOTER_KD = 0.0;
    public static double SHOOTER_KI = 0.0;
    // Largest power the I term may add, so it can't wind up during spin-up.
    public static double SHOOTER_MAX_INTEGRAL_POWER = 0.2;
    // Smooths the measured velocity: 0 = off, 0.3-0.5 if the velocity reading is jumpy.
    // Higher values react to shots later, so keep it as low as works.
    public static double SHOOTER_VELOCITY_FILTER = 0.0;
    // Scales shooter power by NOMINAL / battery voltage, so kF means "power per tps at 12 V"
    // and the wheel holds the same speed as the battery drains.
    public static boolean SHOOTER_VOLTAGE_COMPENSATION = true;
    public static double SHOOTER_NOMINAL_VOLTAGE = 12.0;
    // Flip if the flywheel spins backwards (pieces should go up the hood).
    public static boolean SHOOTER_REVERSED = false;
    // A shot is counted when the wheel drops this far below target (after being at speed).
    // Watch "Shooter velocity (tps)" on the Driver Station while shooting and set this to about
    // half the typical dip. Must be bigger than SHOOTER_VELOCITY_TOLERANCE.
    public static double SHOOTER_SHOT_DROP_TPS = 150.0;
    // TeleOp kickback: when the trigger spins the wheel up from a stop, it first runs
    // backwards at this power for this long to push pollen off the wheel. 0 s turns it off.
    public static double SHOOTER_KICKBACK_POWER = 0.3;
    public static double SHOOTER_KICKBACK_SECONDS = 0.25;

    // Drive encoders (no odometry pods, so distance comes from the drive motors).
    // Calibrate: push the robot exactly 48 in forward, read "Forward ticks" on telemetry,
    // and set DRIVE_TICKS_PER_INCH = ticks / 48. Do the same sideways for strafe, which
    // usually needs more ticks per inch because mecanum rollers slip.
    public static double DRIVE_TICKS_PER_INCH = 30.0;
    public static double STRAFE_TICKS_PER_INCH = 34.0;
    // Set true if "Forward ticks" stays near 0 when pushing forward (the right-side
    // encoders aren't flipped along with the reversed right motors).
    public static boolean FLIP_RIGHT_ENCODERS = false;

    // Auto drive control. Powers are 0 to 1; errors are inches / degrees.
    public static double AUTO_DRIVE_KP = 0.05;
    public static double AUTO_DRIVE_MAX_POWER = 0.5;
    public static double AUTO_DRIVE_MIN_POWER = 0.12;
    public static double AUTO_DRIVE_TOLERANCE_IN = 0.75;
    public static double AUTO_HEADING_KP = 0.02;
    public static double AUTO_TURN_KP = 0.015;
    public static double AUTO_TURN_MAX_POWER = 0.4;
    public static double AUTO_TURN_MIN_POWER = 0.08;
    public static double AUTO_TURN_TOLERANCE_DEG = 1.5;
    // How long the heading must stay within tolerance before a turn counts as finished.
    public static double AUTO_TURN_SETTLE_S = 0.15;

    // Shoot-and-park auto. Start centered on tile C1 (red, back to the audience wall) or D6
    // (blue, back to the rear wall), facing the hive. Heading is counterclockwise-positive
    // and zeroed at the start. Distances are robot-relative and worked out for an 18 in.
    // robot from the manual's field drawings: placeholders, measure on the field. The
    // field is point-symmetric, so the same numbers work for both alliances.
    // Wait this long after START before moving, e.g. to stay out of a partner's way.
    public static double AUTO_START_DELAY_S = 0.0;
    // Rough turn toward the hive before the camera takes over. From C1/D6 our CELLS are
    // about straight ahead, so this starts at 0.
    public static double AUTO_AIM_HEADING_DEG = 0.0;
    // The flywheel spins up for this long (while the robot aims) before the intake starts
    // feeding. If aiming takes longer, feeding starts once aiming is done.
    public static double AUTO_SPIN_UP_SECONDS = 4.0;
    // Feeding stops once AUTO_SHOT_COUNT shots are counted, or after AUTO_FEED_SECONDS
    // at most (in case a shot isn't detected or the wheel never reaches speed).
    public static int AUTO_SHOT_COUNT = 4;
    public static double AUTO_FEED_SECONDS = 3.0;
    // Park route: off the wall (LEAVE), strafe left out of the hive's columns, drive up
    // to the LOADING ZONE's row (red A5 / blue F2), then strafe left into it (PARK).
    // Strafes are positive = right, so left is negative.
    public static double AUTO_OFF_WALL_IN = 4.0;
    public static double AUTO_STRAFE_CLEAR_HIVE_IN = -26.0;
    public static double AUTO_FORWARD_TO_ZONE_IN = 95.0;
    public static double AUTO_STRAFE_INTO_ZONE_IN = -20.0;

    // Drive-forward auto (LEAVE only). Placeholder: measure on the field.
    public static double AUTO_LEAVE_FORWARD_IN = 24.0;

    // Vision: Logitech C270 reading the AprilTags under the hive to fine-tune the aim.
    // Positive trim turns the aim counterclockwise (left). Shoot, then adjust this until
    // shots land centered left to right.
    public static double AIM_TRIM_DEG = 0.0;
    // How far the camera sits to the right of the shooter's center, in inches (negative
    // if it's to the left). Leave at 0 if the camera is centered over the shooter.
    public static double VISION_CAMERA_OFFSET_RIGHT_IN = 0.0;
    // How far the camera is tilted up from level, in degrees. The hive tags are on the
    // bottom of each CELL, 30 to 50 in. above the tiles and facing down, so the camera has
    // to look up at them. Measure the real mount angle and set it here; the aim math
    // uses it. About 35 is a starting guess for a camera ~12 in. up shooting from C1/D6.
    public static double VISION_CAMERA_PITCH_DEG = 35.0;
    // How long to hold still and average camera frames before correcting the aim.
    public static double VISION_SETTLE_S = 0.25;
    // Give up on the camera and shoot at the IMU heading if the hive isn't seen by then.
    public static double VISION_TIMEOUT_S = 0.5;
    // A short exposure stops motion blur, and gain brightens the picture back up. The
    // tags face down, so they're in the hive's shadow with bright arena lights behind
    // them; automatic exposure would darken them, which is why this is manual. Raise
    // exposure/gain if the tags look gray instead of black and white on the DS Camera
    // Stream. Exposure 0 or less = camera's automatic mode. C270 gain runs 0 to 255;
    // out-of-range values are clamped.
    public static double VISION_EXPOSURE_MS = 6.0;
    public static int VISION_GAIN = 200;
    // Detect on a downscaled image. Higher is faster but sees tags at a shorter range.
    // From the start tile the 3.25 in. tags are roughly 40-60 in. away at a steep angle,
    // only ~20-40 px across at 640x480, so keep this at 1 (full resolution).
    public static double VISION_DECIMATION = 1.0;
}
