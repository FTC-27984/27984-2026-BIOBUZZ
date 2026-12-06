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

    // Indexer - REV Smart Robot Servo. Positions are 0.0 to 1.0.
    // Standard (angle) mode: set these to the blocking and open angles.
    // Continuous mode: hold = 0.5 (stopped), feed = 1.0 (or 0.0 if it spins backwards).
    public static double INDEXER_HOLD_POSITION = 0.5;
    public static double INDEXER_FEED_POSITION = 1.0;
}
