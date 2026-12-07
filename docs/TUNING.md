# Tuning

Every tuning number lives in one file: [`TuningConfig.java`](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/TuningConfig.java). You can change them live from Panels without redeploying.

## How to change a number (Panels)

1. Connect your laptop to the **robot's WiFi** (same one as the Driver Station).
2. Open **http://192.168.43.1:8001** in a browser.
3. Go to **Configurables → TuningConfig**, change a value, press **Enter**.

> **Panels does not save.** When the robot restarts, your changes are gone. When a number works, type it into `TuningConfig.java` and commit it.

When changes kick in:

- **Right away:** shooter numbers, turn/drive power numbers, camera numbers
- **Next time you press START:** auto distances and angles (`AUTO_*` distances and headings)
- **Only after editing the code and redeploying:** `HUB_LOGO_FACING_DIRECTION`, `HUB_USB_FACING_DIRECTION`, and the intake power (hard-coded as `INTAKE_POWER` in `IntakeSubsystem.java`)

The **Graph** panel can plot any telemetry line. That's how you tune the shooter.

## Tune in this order

Each step depends on the one before it. Use **Main TeleOp** unless it says otherwise.

### 1. Hub direction

Turn the robot **counterclockwise** by hand and watch **Heading (deg)**.

| What you see | Fix |
|---|---|
| Heading goes up | Good |
| Heading goes down or jumps around | Change `HUB_LOGO_FACING_DIRECTION` / `HUB_USB_FACING_DIRECTION` in code to match how the hub is mounted, then redeploy |

### 2. Shooter speed

Open a Panels graph of **Shooter velocity (tps)** and **Shooter target (tps)**. Hold the right trigger on gamepad 2.

1. Set `SHOOTER_KP` to 0.
2. Raise `SHOOTER_KV` until the velocity line sits close to the target line.
3. Add `SHOOTER_KP` back a little at a time until the wheel gets back to speed quickly after each shot, without wobbling.

| What you see | Fix |
|---|---|
| Wheel spins backwards | Flip `SHOOTER_REVERSED`, then restart the OpMode |
| Never reaches target | Raise `SHOOTER_KV`. Keep the target under ~2500 |
| Wobbles up and down around target | Lower `SHOOTER_KP` |
| Slow to recover after a shot | Raise `SHOOTER_KP` |
| **Shooter at speed** flickers on and off | Raise `SHOOTER_VELOCITY_TOLERANCE` a bit |
| Shots go too short / too far | Change `SHOOTER_TARGET_VELOCITY` |

### 3. Shot counting

The auto counts shots by watching the wheel slow down each time a pollen goes through.

1. Shoot a few pollen and watch how far the velocity dips on the graph.
2. Set `SHOOTER_SHOT_DROP_TPS` to about **half that dip**. It must be bigger than `SHOOTER_VELOCITY_TOLERANCE`.
3. Shoot 4 and check **Shots counted** goes up by exactly 4.

| What you see | Fix |
|---|---|
| Counts too many | Raise `SHOOTER_SHOT_DROP_TPS` |
| Counts too few | Lower `SHOOTER_SHOT_DROP_TPS` |

### 4. Indexer

The indexer servo only feeds while the shooter is at speed.

| Servo mode | Set |
|---|---|
| Normal (angle) | `INDEXER_HOLD_POSITION` = blocking angle, `INDEXER_FEED_POSITION` = open angle (0.0 to 1.0) |
| Continuous (spinning) | Hold = `0.5`, feed = `1.0` (or `0.0` if it spins the wrong way) |

### 5. Drive distance

The robot measures distance with the wheel encoders. Robot on the floor, not driving:

1. Push it **exactly 48 in forward** by hand. Set `DRIVE_TICKS_PER_INCH` = **Forward ticks** ÷ 48.
2. Push it **exactly 48 in right**. Set `STRAFE_TICKS_PER_INCH` = **Strafe ticks** ÷ 48.
3. Check: push it 24 in forward. **Forward (in)** should say about 24.

| What you see | Fix |
|---|---|
| Forward ticks stays near 0 | Set `FLIP_RIGHT_ENCODERS` = true |
| Forward ticks is negative | Motor directions are wrong. Fix those first |

### 6. Auto turning and driving

Run an auto with shooting turned off: temporarily set `AUTO_FEED_SECONDS` = 0 and `AUTO_SPIN_UP_TIMEOUT_S` = 0.1. Put them back to 3 and 3 when done.

| What you see | Fix |
|---|---|
| Turn overshoots or wobbles | Lower `AUTO_TURN_KP` |
| Turn stops short of the target | Raise `AUTO_TURN_MIN_POWER` |
| Robot shoots while still turning | Raise `AUTO_TURN_SETTLE_S` |
| Robot curves when it should drive straight | Raise `AUTO_HEADING_KP` a little |
| Distances are inconsistent (wheels slipping) | Lower `AUTO_DRIVE_MAX_POWER` |
| Drive stops short | Raise `AUTO_DRIVE_MIN_POWER` |

### 7. Camera

The camera looks up at the AprilTags under the hive to fine-tune the aim. Watch it on the Driver Station: three-dot menu → **Camera Stream**.

1. Measure how far the camera is tilted up from level. Put it in `VISION_CAMERA_PITCH_DEG` (about 35).
2. If the camera isn't centered over the shooter, measure how far right it sits and put it in `VISION_CAMERA_OFFSET_RIGHT_IN` (negative if it's to the left).
3. Init the auto and check telemetry shows **Vision target seen = true**.

| What you see | Fix |
|---|---|
| Tags look gray, or the Hive line flickers | Raise `VISION_EXPOSURE_MS` or `VISION_GAIN` |
| Hive line drops out when the robot moves | Lower `VISION_EXPOSURE_MS`, raise `VISION_GAIN` |
| Turning the robot 5° changes the bearing by a lot more or less than 5° | `VISION_CAMERA_PITCH_DEG` is wrong. Re-measure |
| Shots land left or right of center | Change `AIM_TRIM_DEG`. Positive moves the aim left |
| Camera got bumped | Re-measure the tilt, then re-check `AIM_TRIM_DEG` |

### 8. Auto shot and park

See [AUTO.md](AUTO.md) for the full test. The numbers:

| Number | What it does | Change it if |
|---|---|---|
| `AUTO_AIM_HEADING_DEG` | Rough turn toward the hive before the camera takes over | The hive isn't in the camera's view after the turn. Flip the sign if it turns the wrong way |
| `AUTO_OFF_WALL_IN` | How far it drives off the wall | It's still touching the wall at the end |
| `AUTO_STRAFE_TO_ZONE_IN` | How far it strafes into the loading zone | It doesn't end in the zone. Flip the sign if it goes the wrong way |
| `AUTO_FEED_SECONDS` | Max time spent feeding | Not all 4 pollen leave the robot |
| `AUTO_START_DELAY_S` | Wait before moving | Your partner robot is in the way |
| `AUTO_LEAVE_FORWARD_IN` | How far the Drive Forward backup auto drives | It's still touching the wall, or it runs into something |

## Leave these alone

Unless you have a specific reason: `DRIVE_SPEED_MULTIPLIER`, `STRAFE_MULTIPLIER`, `SHOOTER_KI`, `SHOOTER_KD`, `SHOOTER_KS`, `AUTO_DRIVE_KP`, `AUTO_DRIVE_TOLERANCE_IN`, `AUTO_TURN_MAX_POWER`, `AUTO_TURN_TOLERANCE_DEG`, `AUTO_SHOT_COUNT`, `VISION_SETTLE_S`, `VISION_TIMEOUT_S`, `VISION_DECIMATION`. Each one has a comment in `TuningConfig.java` explaining it.

## Panels problems

| Problem | Fix |
|---|---|
| Page won't load | Make sure you're on the robot's WiFi and the URL starts with `http://` (not https) |
| Telemetry panel is empty | That OpMode doesn't send telemetry to Panels. Only Main TeleOp and the autos do |
| Changed a value, nothing happened | It may only be read at START. Stop and re-run the OpMode |
| Good values disappeared | The robot restarted. Always copy good values into `TuningConfig.java` |

Don't connect a laptop to the robot during matches. Panels is for the pits and practice field.
