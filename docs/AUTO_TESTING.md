# Testing the Shoot + Park Auto

How to get [`ShootParkAuto`](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/auto/ShootParkAuto.java) ("Shoot + Park Red" / "Shoot + Park Blue" on the Driver Station) working on a practice field. Do the steps in order: each one depends on the one before it.

All numbers below live in [`TuningConfig.java`](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/TuningConfig.java) and can be changed live from Panels (`192.168.43.1:8001`) without redeploying. Once a value works, copy it into `TuningConfig.java` so it isn't lost when the robot restarts.

## What you need

- Practice field tiles with the perimeter wall (at least the alliance wall and tiles A4/A5)
- Tape to mark the start spot and the loading zone (23 in wide x 11 in deep, against the wall on tile A5)
- A tape measure
- 4 pollen, and a hive if you have one (a box at the right height works for drive and shot practice). Camera aiming (step 4) needs the real hive, or at least printed AprilTags from FIRST's field resources mounted face-down at the same height and tilt. Set the hive up the way it starts a match: red's audience-side CELL tipped up, blue's opposite-side CELL tipped up.
- A fully charged battery, and a spare. Low batteries change how far the robot drives.

## 1. Check the hardware (on blocks, wheels off the ground)

Run **Main TeleOp** and check telemetry:

- [ ] Each wheel spins forward when driving forward
- [ ] **Heading (deg)** goes **up** when you turn the robot counterclockwise by hand. If it goes down or jumps around, fix `HUB_LOGO_FACING_DIRECTION` / `HUB_USB_FACING_DIRECTION`.
- [ ] The flywheel reaches speed (**Shooter at speed** = true) and the indexer feeds

## 2. Calibrate the drive encoders

Robot on the floor, **Main TeleOp** running, not driving:

1. Mark where the robot is. Push it **exactly 48 in forward** by hand, keeping it straight.
2. Read **Forward ticks**. Set `DRIVE_TICKS_PER_INCH = ticks / 48`.
   - If Forward ticks stays near 0, set `FLIP_RIGHT_ENCODERS = true` and try again.
   - If it's negative, the motor directions are wrong. Fix those first.
3. Push it **exactly 48 in to the right**. Read **Strafe ticks** and set `STRAFE_TICKS_PER_INCH = ticks / 48`.
4. Check: push it 24 in forward and make sure **Forward (in)** reads about 24.

- [ ] Forward reads within 0.5 in over 24 in
- [ ] Strafe reads within 1 in over 24 in

## 3. Test the drive and turn pieces

Clear space, no shooting yet. Temporarily set `AUTO_FEED_SECONDS = 0` and `AUTO_SPIN_UP_TIMEOUT_S = 0.1` so the auto skips straight to driving.

- [ ] **Turn:** the robot turns toward the hive and stops within about 1.5°. If it turns the wrong way, flip the sign of `AUTO_AIM_HEADING_DEG`. If it overshoots or wobbles, lower `AUTO_TURN_KP`. If it stops short, raise `AUTO_TURN_MIN_POWER`.
- [ ] **Drive off the wall:** the robot moves about 4 in and stops without drifting sideways. If it curves, raise `AUTO_HEADING_KP` a little.
- [ ] **Strafe:** the robot strafes toward the loading zone. If it goes the other way, flip the sign of `AUTO_STRAFE_TO_ZONE_IN`.

Measure where it actually ended up versus where it should be, and adjust the distances.

## 4. Aim with the camera

Needs the C270 mounted (see the "Camera" section of SETUP.md) and the hive in place. Put the robot on the start tile and init the auto for your alliance ("Shoot + Park Red" or "Shoot + Park Blue"). Open the DS three-dot menu → **Camera Stream** to see what the camera sees.

- [ ] **Detection:** during init, telemetry shows a **Hive** line marked **UP** for your alliance's upward CELL (at the start of a match that's RED AUDIENCE for red, BLUE SCORING for blue), with a steady bearing, and **Vision target seen** = true. Write down which CELLS show up from the start tile, and what percent of each one's tags. If the tags look gray or the line flickers, raise `VISION_EXPOSURE_MS` / `VISION_GAIN`: the tags face down and sit in the hive's shadow.
- [ ] **Blur:** turn the robot slowly by hand. If the hive line flickers out, lower `VISION_EXPOSURE_MS` and raise `VISION_GAIN` until it holds.
- [ ] **Bearing:** first set `VISION_CAMERA_PITCH_DEG` to the camera's measured tilt. Then turn the robot about 5° by hand. The bearing changes by about 5° (if it changes by noticeably more or less, the tilt setting is off), and it goes **up** when you turn the robot clockwise (the hive moves left in the picture). If it goes the wrong way, the camera is mounted upside down or mirrored.
- [ ] **Aim:** run the auto with shooting disabled (as in step 3). After the rough turn, the **Aim** line shows the bearing and the robot turns to face the center of the hive. Try it from a few slightly different starting angles; it should end up pointed the same way each time.
- [ ] **After a tip:** tip your hive to its other position by hand. The **UP** mark moves to your other CELL, and the aim follows it.
- [ ] **Fallback:** cover the camera and run it again. **Aim** says "hive not seen" and the auto carries on at the IMU heading without stalling.

Once shooting works (step 5), adjust `AIM_TRIM_DEG` until shots land centered left to right.

## 5. Tune the shot

Put `AUTO_FEED_SECONDS` back to 3 and `AUTO_SPIN_UP_TIMEOUT_S` back to 3.

First set up shot counting, which lets the auto stop feeding as soon as all 4 are out:

1. In Main TeleOp, open a Panels graph of `Shooter velocity (tps)` and shoot a few pollen.
2. Note how far the speed dips on each shot. Set `SHOOTER_SHOT_DROP_TPS` to about half that dip (it must be bigger than `SHOOTER_VELOCITY_TOLERANCE`).
3. Shoot 4 more and check **Shots counted** goes up by exactly 4. If it counts too many, raise the drop; too few, lower it.

Then tune the shot itself:

1. Square the robot against the wall on the A4 tape mark, facing the field, with 4 pollen loaded.
2. Run the auto and watch where the shots land.
3. Adjust **one thing at a time**:
   - Shots go left or right: change `AUTO_AIM_HEADING_DEG` by 1-2°
   - Shots are short or long: change `SHOOTER_TARGET_VELOCITY`
   - Not all 4 leave the robot: check **Shots counted**. If it reached 4 early, raise `SHOOTER_SHOT_DROP_TPS`; otherwise raise `AUTO_FEED_SECONDS` (the time limit)
   - Robot shoots while still turning: raise `AUTO_TURN_SETTLE_S`
4. Once it looks good, do **10 runs in a row** and write down how many of the 4 go in each time.

- [ ] At least 3 of 4 go in on most runs

## 6. Test the park

- [ ] The robot ends **at least partly inside** the loading zone tape
- [ ] The robot is **not touching the wall** at the end (that's needed for LEAVE)
- [ ] The whole auto finishes with time to spare. Time it with a phone; it should be well under 30 s.

## 7. Full runs, match-style

Run the full auto **10 times in a row**, setting the robot up the way drive team will at a match: square on the wall, on the tape mark, INIT, then start.

Log each run:

| Run | Pollen in (of 4) | Parked? | Off the wall? | Time (s) | Battery (V) | Notes |
|-----|------------------|---------|---------------|----------|-------------|-------|
| 1   |                  |         |               |          |             |       |
| 2   |                  |         |               |          |             |       |
| ... |                  |         |               |          |             |       |

**Done when:** it parks 10/10 and gets at least 3 of 4 pollen in most runs.

## Things to watch for

- **Setup matters most.** If the robot isn't squared on the wall at start, the aim is off. Make the start spot easy to repeat with tape or a jig.
- **Battery:** test with a battery around 12.5-13 V, because that's what you'll have at matches. If results change a lot as the battery drains, write it down.
- **Wheel slip:** if distances are inconsistent, lower `AUTO_DRIVE_MAX_POWER`.
- **Blue side:** the field should be point-symmetric, so the same numbers should work from tile F3. Check this with a few runs before relying on it.
- **Camera:** glare from the arena lights on the clear plastic under each CELL can wash out a tag. If the hive line drops out at certain spots, try a slightly different start angle or more exposure. If the camera gets bumped, re-measure `VISION_CAMERA_PITCH_DEG` and re-check `AIM_TRIM_DEG`.
- **Partner robot:** agree before each match who starts on A4 and who takes another spot. If your paths could cross, set `AUTO_START_DELAY_S` in Panels so one robot waits.
