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
    // stick inputs (and field-centric driving) go the intended direction. Typically ~1.1.
    public static double STRAFE_MULTIPLIER = 1.1;

    // Which way the Control/Expansion Hub is physically mounted on the robot - the
    // built-in IMU needs this to report correct heading. Not Panels-editable (enum
    // constants, not primitives); set these directly to match your hub's mounting.
    public static RevHubOrientationOnRobot.LogoFacingDirection HUB_LOGO_FACING_DIRECTION =
            RevHubOrientationOnRobot.LogoFacingDirection.UP;
    public static RevHubOrientationOnRobot.UsbFacingDirection HUB_USB_FACING_DIRECTION =
            RevHubOrientationOnRobot.UsbFacingDirection.BACKWARD;

    // Shooter - single-motor flywheel. Velocities are encoder ticks per second.
    // Motor: REV HD Hex on an UltraPlanetary gearbox at 1:1 (no cartridges), which has a
    // free speed of 6000 RPM and 28 ticks/rev, so it tops out near 2800 tps and kV starts at
    // about 1/2800. Under load it will run a bit slower, so keep the target below ~2500.
    // Spec: 12V, 0.4A no-load, 8.5A stall, 0.105 Nm stall torque, 15W max output.
    // No-load draw is ~5% of stall, so if the wheel undershoots at low speeds try kS ~0.05.
    // Placeholders: tune kV first, then add kP.
    public static double SHOOTER_TARGET_VELOCITY = 2000.0;
    public static double SHOOTER_VELOCITY_TOLERANCE = 50.0;
    public static double SHOOTER_KP = 0.0005;
    public static double SHOOTER_KI = 0.0;
    public static double SHOOTER_KD = 0.0;
    public static double SHOOTER_KV = 0.00036;
    public static double SHOOTER_KS = 0.0;
    // Flip if the flywheel spins backwards (pieces should go up the hood).
    public static boolean SHOOTER_REVERSED = false;
    // A shot is counted when the wheel drops this far below target (after being at speed).
    // Watch "Shooter velocity (tps)" in a Panels graph while shooting and set this to about
    // half the typical dip. Must be bigger than SHOOTER_VELOCITY_TOLERANCE.
    public static double SHOOTER_SHOT_DROP_TPS = 150.0;

    // Indexer - REV Smart Robot Servo. Positions are 0.0 to 1.0.
    // Standard (angle) mode: set these to the blocking and open angles.
    // Continuous mode: hold = 0.5 (stopped), feed = 1.0 (or 0.0 if it spins backwards).
    public static double INDEXER_HOLD_POSITION = 0.5;
    public static double INDEXER_FEED_POSITION = 1.0;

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

    // Shoot-and-park auto (start squared on the alliance wall at tile A4, facing the field).
    // Heading is counterclockwise-positive and zeroed at the start. All placeholders:
    // measure on the field. The field is point-symmetric, so the same numbers should
    // work from the matching blue start (F3).
    // Wait this long after START before moving, e.g. to stay out of a partner's way.
    public static double AUTO_START_DELAY_S = 0.0;
    public static double AUTO_AIM_HEADING_DEG = 13.0;
    public static double AUTO_SPIN_UP_TIMEOUT_S = 3.0;
    // Feeding stops once AUTO_SHOT_COUNT shots are counted, or after AUTO_FEED_SECONDS
    // at most (in case a shot isn't detected or the wheel never reaches speed).
    public static int AUTO_SHOT_COUNT = 4;
    public static double AUTO_FEED_SECONDS = 3.0;
    public static double AUTO_OFF_WALL_IN = 4.0;
    // Positive = strafe right. Flip the sign if the robot strafes away from the loading zone.
    public static double AUTO_STRAFE_TO_ZONE_IN = 19.0;
}
