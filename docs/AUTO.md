# Autonomous

There are two autos:

- **Shoot + Park** (the main one). Pick **Red** or **Blue** on the Driver Station to match your alliance.
- **Drive Forward**, a backup for when the shooter or camera is down. See [Drive Forward](#drive-forward) at the bottom.

## What it does

1. Waits `AUTO_START_DELAY_S` (normally 0)
2. Spins up the shooter (the hive is straight ahead, so there's no big turn)
3. Uses the camera to aim at your alliance's hive cell that's facing up. If the camera can't see it, it shoots anyway
4. Shoots all 4 pollen
5. Turns back straight and drives off the wall (LEAVE)
6. Goes around the hive to the loading zone (PARK): strafes left out of the hive's columns, drives up to the loading zone's row, then strafes left into it

Tiles use the manual's grid: standing with the audience, columns **A–F** run left to right and rows **1–6** run from the audience wall to the back wall. Red is on the left (A–C), blue on the right (D–F).

Worth: LEAVE 3 + PARK 5, plus whatever pollen goes in.

## Match setup

1. Pick **Shoot + Park Red** or **Shoot + Park Blue**.
2. Put the robot **centered on its tile with its back squared against the wall, facing the hive**:
   - **Red: tile C1**, back against the **audience wall**
   - **Blue: tile D6**, back against the **back wall**

   Squaring it up matters most. The aim and the park route depend on it. Keep the whole robot inside its column: the line between columns C and D is the edge of your side, and crossing it breaks the starting rule (G304). The route is worked out for a robot centered on the tile.
3. Load 4 pollen.
4. Press INIT. Check telemetry says **Vision target seen = true**.
5. Agree with your partner who goes where. If you might crash, set `AUTO_START_DELAY_S` in Panels before the match. Keep it under about 5 s, or the robot may not reach the loading zone before AUTO ends.

## Testing it

Tune everything in [TUNING.md](TUNING.md) first. Then:

**You need:** practice tiles with the walls, tape for the start spot (C1) and the loading zone (23 in wide × 11 in deep, against the left wall on tile A5), 4 pollen, the hive in the middle of the field (or something the same size, so you can check the robot drives around it), printed AprilTags at the right height, a charged battery (~12.5–13 V).

Check each one:

- [ ] The camera finds the hive from the start tile
- [ ] Shots land centered (fix with `AIM_TRIM_DEG`)
- [ ] All 4 pollen leave the robot
- [ ] Clears the hive and the pollen in the corner when it strafes and drives up
- [ ] Ends at least partly inside the loading zone
- [ ] **Not touching the wall** at the end (needed for LEAVE)
- [ ] Cover the camera: it still shoots and parks without getting stuck
- [ ] Finishes well under 30 seconds

Then do **10 runs in a row**, set up exactly like a match:

| Run | Pollen in (of 4) | Parked? | Off wall? | Time (s) | Battery (V) | Notes |
|---|---|---|---|---|---|---|
| 1 | | | | | | |
| 2 | | | | | | |
| ... | | | | | | |

**Done when:** it parks 10 out of 10 and gets at least 3 of 4 pollen in on most runs.

## Tips

- Test blue too. The same numbers should work from D6 (the field is the same rotated 180°), but check a few runs.
- If results change as the battery drains, write it down.
- Bright arena lights can wash out the tags. Try a slightly different start angle or more exposure.

## Drive Forward

A backup that only scores LEAVE (3 points). Use it if Shoot + Park can't run.

1. Waits `AUTO_START_DELAY_S` (normally 0)
2. Drives forward `AUTO_LEAVE_FORWARD_IN` inches on the wheel encoders. It doesn't use the IMU to correct its heading, so it goes wherever it's pointed at the start

**Setup:** pick **Drive Forward**, then put the robot squared against the alliance wall, facing the field, with a clear path ahead. It works from either alliance.

**Testing:** tune auto driving first ([TUNING.md](TUNING.md) section 4). Then check that it ends **not touching the wall**, doesn't drift badly to one side, and stays out of your partner's path. Change `AUTO_LEAVE_FORWARD_IN` if it doesn't.
