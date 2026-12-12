# Shooter tuning

The auto plan is simple: put the robot against the wall facing the hive (tile **C1** for red, **D6** for blue), shoot the 4 preloaded pollen, then leave and park. Because the robot **always shoots from the same spot**, we don't need a shot that works from everywhere. We need **one speed tuned for that spot**. Do all of this tuning from there.

Every number below is in [`TuningConfig.java`](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/TuningConfig.java) and can be changed live from Panels (see [TUNING.md](TUNING.md) for how). Shooter numbers take effect right away, no restart needed.

> **Panels does not save.** When a number works, type it into `TuningConfig.java` and commit it, or it's gone the next time the robot restarts.

## What you need

- The robot set up exactly like the auto start: centered on tile **C1** with its back squared against the audience wall, facing the hive (see [AUTO.md](AUTO.md)). Tune from red; blue's D6 start is the same shot rotated 180°
- The hive (or a target at the right height and distance)
- At least 4 pollen, ideally 8+ so you can reload fast
- A charged battery (12.5–13 V). Shooter power is scaled by battery voltage (**Battery (V)** on telemetry), so the speed it holds shouldn't change as the battery drains, but a low battery still has less top-end power, so spin-up and recovery get slower. Tune on a good battery, then check on a tired one
- A laptop on the robot's WiFi with Panels open, and a **Graph** of `Shooter velocity (tps)` and `Shooter target (tps)`

Run **Shooter TeleOp** (or **Main TeleOp**). Gamepad 2: **hold right trigger** to spin up. In Main TeleOp, **D-pad up** runs the intake in to feed pollen into the wheel; in Shooter TeleOp, feed by hand. Wait for **Shooter at speed** before feeding.

## 1. Direction

Spin up the shooter with no pollen loaded.

| What you see | Fix |
|---|---|
| Wheel spins the way that sends pollen up the hood | Good |
| Wheel spins backwards | Flip `SHOOTER_REVERSED`, then stop and re-run the OpMode |

## 2. Feeding

The intake pushes pollen straight into the flywheel. There's nothing holding pollen back, so the intake feeds whenever it's on, whether or not the wheel is at speed.

Check: with the wheel at speed, D-pad up (Main TeleOp) sends pollen up the hood, and pressing it again stops them. D-pad down pushes pollen back out to clear a jam. If D-pad up sends pollen the wrong way, the intake motor is wired or mounted backwards: change `INTAKE_POWER` in `IntakeSubsystem.java` from `1` to `-1` and redeploy.

## 3. Hold the speed (kF, then kP)

The controller is feedforward (`SHOOTER_KF` × target) plus a correction (`SHOOTER_KP` × error). Get the feedforward close first so the correction only has to clean up.

1. Set `SHOOTER_KP` to **0**.
2. Hold right trigger. Raise or lower `SHOOTER_KF` until the velocity line sits **just under** the target line. Start around `0.00036`. At a 2000 target that's about 72% power at 12 V (kF is "power per tps at 12 V", so **Shooter power** reads a bit lower on a fuller battery). Tune it at the speed you'll actually shoot: kF tuned at one speed can be well off at another. If step 5 moves the target by more than ~200, come back and re-check kF.
3. Tune `SHOOTER_KP` with a **two-speed test**, which stands in for the dip a shot causes:
   1. Hold right trigger the whole time.
   2. In Panels, drop `SHOOTER_TARGET_VELOCITY` by about 500 (e.g. 2000 → 1500), let it settle, then put it back. It takes effect right away.
   3. Watch the graph as the wheel climbs back up to the higher speed.
   4. Raise `SHOOTER_KP` in **big steps** (double it each time, starting at `0.0005`) and repeat until the velocity line **overshoots** the target on the way up.
   5. Back `SHOOTER_KP` off about 10% from where it started overshooting. That's your value.

   **Judge only the climb back up, not the drop.** The shooter never pushes the wheel backwards to slow it down (power stays between 0 and 1, and the wheel coasts), so dropping to a lower speed is always slow whatever kP is. Recovering after a shot is a climb, and that's what matters.

   A big kP is fine. Power is capped at 1.0, so after a shot it just runs full power until it's nearly back to speed, which is the fastest recovery the motor can do.

| What you see | Fix |
|---|---|
| Velocity sits well under target | Raise `SHOOTER_KF` |
| Velocity sits above target with `SHOOTER_KP` at 0 | Lower `SHOOTER_KF` |
| Overshoots the target when climbing back up | Lower `SHOOTER_KP` about 10% |
| Velocity wobbles up and down around target | Lower `SHOOTER_KP` |
| Slows down slowly when you lower the target | Normal. The wheel coasts down; kP can't speed that up |
| Slow to come back up after a shot | Raise `SHOOTER_KP` |
| **Shooter power** is stuck at 1.0 and it still can't reach target | The target is more than the motor can do. Lower `SHOOTER_TARGET_VELOCITY` (stay under ~2500) or check for friction |
| Undershoots only at low targets | Try `SHOOTER_KS` around `0.05` |
| Velocity line is jagged even when nothing is happening | Set `SHOOTER_VELOCITY_FILTER` to `0.3`. Go higher only if needed: it makes the controller see each shot's dip later |

Usually you can leave `SHOOTER_KI` and `SHOOTER_KD` at 0. If the velocity settles a steady amount **under** target and kF tweaks don't fix it, add a small `SHOOTER_KI` (start around `0.0001`) to pull it the rest of the way. `SHOOTER_MAX_INTEGRAL_POWER` caps how much it can add.

## 4. "At speed" window

`SHOOTER_VELOCITY_TOLERANCE` is how close to target counts as **Shooter at speed**. The auto waits for this before it starts the intake, and shot counting re-arms inside this window.

| What you see | Fix |
|---|---|
| **Shooter at speed** flickers on and off while the wheel is steady | Raise it a little (e.g. 50 → 75) |
| Shots vary a lot even though it says at speed | Lower it, so it only feeds when the speed is really right |

## 5. Pick the speed for the wall shot

This is the step that matters most. Robot on C1 against the wall, aimed at the hive.

1. Shoot 4 pollen at the current `SHOOTER_TARGET_VELOCITY` (2000 to start).
2. Watch where they land:
   - **Short:** raise the target by 50–100
   - **Long:** lower it by 50–100
3. Repeat until most shots go in. Then do smaller steps (25) to find the middle of the range that scores.
4. Shoot **3 sets of 4** at the final number to make sure it's consistent.

Write down every attempt:

| Target (tps) | In (of 4) | Short / long / in | Battery (V) | Notes |
|---|---|---|---|---|
| 2000 | | | | |
| | | | | |

Pick the speed in the **middle** of the range that scores, not the edge, so small changes in battery or pollen don't push shots out.

If shots land **left or right** of the hive instead of short or long, that's aim, not speed. Change `AIM_TRIM_DEG` (positive moves the aim left). See the camera section of [TUNING.md](TUNING.md).

## 6. Shot counting

The auto counts shots by watching the wheel slow down each time a pollen goes through. It stops feeding once it has counted 4.

1. Shoot a few pollen and watch how far the velocity dips on the graph.
2. Set `SHOOTER_SHOT_DROP_TPS` to about **half that dip**. It must be bigger than `SHOOTER_VELOCITY_TOLERANCE`.
3. Shoot 4 and check **Shots counted** goes up by exactly 4.

| What you see | Fix |
|---|---|
| Counts too many | Raise `SHOOTER_SHOT_DROP_TPS` |
| Counts too few | Lower `SHOOTER_SHOT_DROP_TPS` |

## 7. Kickback and auto timing

In TeleOp, pulling the trigger with the wheel stopped first runs it **backwards** for a moment (`SHOOTER_KICKBACK_SECONDS` at `SHOOTER_KICKBACK_POWER`) to push pollen off the wheel, then spins up. **Shooter kickback** shows on telemetry while it happens.

| What you see | Fix |
|---|---|
| Pollen still gets flung out weakly at spin-up | Raise `SHOOTER_KICKBACK_SECONDS` (e.g. 0.25 → 0.4) or `SHOOTER_KICKBACK_POWER` |
| Kickback throws pollen out the intake side | Lower `SHOOTER_KICKBACK_POWER` |
| Don't want it | Set `SHOOTER_KICKBACK_SECONDS` to 0 |

In auto there's no kickback. The flywheel spins up for `AUTO_SPIN_UP_SECONDS` while the robot aims, then the intake feeds all 4 pollen, then the robot parks.

| Number | What it does | Change it if |
|---|---|---|
| `AUTO_SPIN_UP_SECONDS` | How long the flywheel spins up (while the robot aims) before the intake starts feeding. Default 4 s | **Shooter at speed** isn't on yet when feeding starts: raise it. Always at speed well before: lower it to save time |
| `AUTO_FEED_SECONDS` | Max time spent feeding, in case a shot isn't counted | Not all 4 pollen leave before it stops |

## 8. Check it in the auto

Run **Shoot + Park** from the wall, set up exactly like a match. All 4 pollen should leave and most should go in. Then do the 10-run test in [AUTO.md](AUTO.md).

## Save your numbers

Once it works, copy these from Panels into `TuningConfig.java` and commit:

`SHOOTER_TARGET_VELOCITY`, `SHOOTER_KF`, `SHOOTER_KP`, `SHOOTER_KI`, `SHOOTER_KS`, `SHOOTER_VELOCITY_FILTER`, `SHOOTER_VELOCITY_TOLERANCE`, `SHOOTER_SHOT_DROP_TPS`, `SHOOTER_REVERSED`, `AIM_TRIM_DEG`

## If something changes later

| What happened | Redo |
|---|---|
| New flywheel wheels, gearing, or motor | Everything from step 3 |
| Hood or compression changed | Step 5 |
| Shots drift as the battery drains | Check **Battery (V)** reads correctly and `SHOOTER_VOLTAGE_COMPENSATION` is on. If the speed holds but recovery is slow, raise `SHOOTER_KP` a little (step 3), then re-check step 5 |
| Intake changed | Step 2 |
