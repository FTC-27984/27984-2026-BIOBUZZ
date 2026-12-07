# Gamepad Controls

Button bindings for every OpMode, taken from the code. If you change a binding, update this file in the same PR.

- Gamepad 1 is the **driver**: driving only.
- Gamepad 2 is the **operator**: intake, shooter and indexer.

## Main TeleOp

The OpMode used in matches. Code: [`MainTeleOp`](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/teleop/MainTeleOp.java) and [`MecanumDriveCommand`](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/commands/MecanumDriveCommand.java).

### Gamepad 1 (driver)

| Input | Action |
|---|---|
| Left stick | Drive forward/back and strafe left/right. Field-centric by default: pushing forward always moves away from the driver, whichever way the robot faces |
| Right stick (left/right) | Turn |
| Left bumper (hold) | Robot-centric driving while held: pushing forward moves the way the robot faces. Use it if the heading has drifted |
| A | Reset heading: the direction the robot faces now becomes "forward" for field-centric driving |

### Gamepad 2 (operator)

| Input | Action |
|---|---|
| D-pad up | Intake on/off |
| D-pad down | Reverse the intake direction. If it's running, it keeps running the other way |
| Right trigger (hold) | Spin up the flywheel. Releasing it stops the flywheel |
| Left trigger (hold) | Feed pollen into the shooter. The indexer only feeds while the flywheel is at speed; it pauses on its own while the wheel recovers between shots |

Triggers count as pressed once they're past halfway.

To shoot, hold the right trigger, wait for **Shooter at speed** on telemetry (or just hold both), then hold the left trigger.

### Before pressing START

Heading is reset when TeleOp starts, so **point the robot away from the driver** before pressing START. If you forget, or the heading drifts during the match, point the robot away from you and press **A**.

## Drivetrain TeleOp

Drivetrain only, for testing and tuning the drive and the IMU. Code: [`DrivetrainTeleOp`](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/teleop/DrivetrainTeleOp.java).

Gamepad 1 driving is the same as Main TeleOp: left stick, right stick, left bumper, and A. Nothing else is bound.

## Intake TeleOp

Intake only, for testing the intake. Code: [`IntakeTeleOp`](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/teleop/IntakeTeleOp.java).

| Input | Action |
|---|---|
| Gamepad 2 D-pad up | Intake on/off |
| Gamepad 2 D-pad down | Reverse the intake direction |

## Autonomous (Shoot + Park Red / Blue)

No gamepad input. Drive team members can't touch the gamepads from the start of the match countdown until the end of auto (Competition Manual G401). The alliance is chosen by picking the Red or Blue OpMode on the Driver Station.

## Free buttons in Main TeleOp

Not bound yet, so these are available for new features:

Gamepad 1 is for driving only, so new mechanism controls go on gamepad 2.

- Gamepad 1 (driving features only, like a slow-mode button): B, X, Y, right bumper, both triggers, D-pad, both stick buttons
- Gamepad 2: A, B, X, Y, both bumpers, D-pad left/right, both sticks and stick buttons
