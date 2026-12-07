# Setup

How to get the code running on the robot.

## 1. Install

- **Android Studio** (Narwhal 3 Feature Drop or newer)
- **Driver Station app** on the Driver Hub or phone

Open this folder in Android Studio and wait for Gradle to finish syncing. The first time takes a few minutes and needs internet.

## 2. Robot configuration

On the Driver Station, make a configuration with these **exact** names. If a name is wrong, the code won't run.

| Name | Type | What it is |
|---|---|---|
| `frontLeft` | Motor | Drive wheel |
| `frontRight` | Motor | Drive wheel |
| `backLeft` | Motor | Drive wheel |
| `backRight` | Motor | Drive wheel |
| `shooter` | Motor | Flywheel (REV HD Hex, 1:1) |
| `intake` | Motor | Intake |
| `indexer` | Servo | REV Smart Robot Servo that feeds pollen into the shooter |
| `Webcam 1` | Webcam | Logitech C270. Plug it straight into the Control Hub, no USB hub |
| `imu` | IMU | Already there by default. Just don't rename it |

Save and activate it.

## 3. Hub direction

The robot needs to know which way the Control Hub is mounted, or field-centric driving will be wrong.

In [`TuningConfig.java`](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/TuningConfig.java), set:

- `HUB_LOGO_FACING_DIRECTION`: which way the REV logo faces
- `HUB_USB_FACING_DIRECTION`: which way the USB ports face

Options: `UP`, `DOWN`, `FORWARD`, `BACKWARD`, `LEFT`, `RIGHT`. These can't be changed in Panels, so redeploy after editing.

## 4. Camera

The camera is only used to aim at the hive in auto.

- Mount it in the middle of the robot, facing the same way as the shooter.
- Tilt it **up about 35°**. The AprilTags are on the bottom of the hive, so it has to look up at them.
- Use a solid bracket, not zip ties. If it moves 1°, every shot misses by 1°.
- Strap down the USB cable so it can't get yanked out.

Then set the tilt and offset numbers (see [TUNING.md](TUNING.md), step 7).

## 5. Deploy

Connect to the Control Hub (USB or WiFi) and press **Run ▶** in Android Studio. Or from a terminal:

```bash
./gradlew installDebug
```

The OpModes then show up on the Driver Station.

## Next

- Buttons: [CONTROLS.md](CONTROLS.md)
- Tuning: [TUNING.md](TUNING.md)

## Problems

| Problem | Fix |
|---|---|
| Gradle sync fails | Make sure you have internet for the first sync |
| OpMode doesn't show up | Check the install finished in Android Studio and the Driver Station is connected to this robot |
| "Unable to find hardware device" | A name in the robot configuration doesn't match the table above |
| Robot drives the wrong way relative to the driver | Hub direction is wrong (step 3). Hold left bumper to drive robot-relative until it's fixed |
