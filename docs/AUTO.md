# Autonomous

There are two autos:

- **Shoot + Park** (the main one). Pick **Red** or **Blue** on the Driver Station to match your alliance.
- **Drive Forward**, a backup for when the shooter or camera is down. See [Drive Forward](#drive-forward) at the bottom.

## What it does

1. Waits `AUTO_START_DELAY_S` (normally 0)
2. Spins up the shooter while turning toward the hive
3. Uses the camera to aim at your alliance's hive cell that's facing up. If the camera can't see it, it shoots anyway
4. Shoots all 4 pollen
5. Turns back straight, drives off the wall, and strafes into the loading zone

Worth: LEAVE 3 + PARK 5, plus whatever pollen goes in.

## Match setup

1. Pick **Shoot + Park Red** or **Shoot + Park Blue**.
2. Put the robot **squared against the alliance wall** on tile **A4** (red) or **F3** (blue), facing the field. Squaring it up matters most. The aim depends on it.
3. Load 4 pollen.
4. Press INIT. Check telemetry says **Vision target seen = true**.
5. Agree with your partner who goes where. If you might crash, set `AUTO_START_DELAY_S` in Panels before the match.

## Testing it

Tune everything in [TUNING.md](TUNING.md) first. Then:

**You need:** practice tiles with the wall, tape for the start spot and the loading zone (23 in wide × 11 in deep, against the wall on tile A5), 4 pollen, the hive (or printed AprilTags at the right height), a charged battery (~12.5–13 V).

Check each one:

- [ ] Turns toward the hive and the camera finds it
- [ ] Shots land centered (fix with `AIM_TRIM_DEG`)
- [ ] All 4 pollen leave the robot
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

- Test blue too. The same numbers should work from F3, but check a few runs.
- If results change as the battery drains, write it down.
- Bright arena lights can wash out the tags. Try a slightly different start angle or more exposure.

## Drive Forward

A backup that only scores LEAVE (3 points). Use it if Shoot + Park can't run.

1. Waits `AUTO_START_DELAY_S` (normally 0)
2. Drives forward `AUTO_LEAVE_FORWARD_IN` inches on the wheel encoders. It doesn't use the IMU to correct its heading, so it goes wherever it's pointed at the start

**Setup:** pick **Drive Forward**, then put the robot squared against the alliance wall, facing the field, with a clear path ahead. It works from either alliance.

**Testing:** tune auto driving first ([TUNING.md](TUNING.md) section 6). Then check that it ends **not touching the wall**, doesn't drift badly to one side, and stays out of your partner's path. Change `AUTO_LEAVE_FORWARD_IN` if it doesn't.
