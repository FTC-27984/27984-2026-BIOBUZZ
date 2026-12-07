# Controls

- **Gamepad 1 = driver.** Only drives.
- **Gamepad 2 = operator.** Intake and shooting.

## Main TeleOp (use this in matches)

### Driver (gamepad 1)

| Button | What it does |
|---|---|
| Left stick | Drive and strafe |
| Right stick (left/right) | Turn |

Driving is **robot-centric**: pushing the stick forward drives the way the robot's front is facing, not away from the driver.

### Operator (gamepad 2)

| Button | What it does |
|---|---|
| D-pad up | Intake on / off |
| D-pad down | Flip intake direction (keeps running if it was on) |
| Right trigger (hold) | Spin up the shooter. Let go to stop it |
| Left trigger (hold) | Feed pollen into the shooter |

**To shoot:** hold the right trigger, then hold the left trigger too. The robot waits until the shooter is fast enough before feeding, so you can just hold both.

## Test OpModes

| OpMode | What it's for | Buttons |
|---|---|---|
| Drivetrain TeleOp | Testing driving only | Same driver buttons as above |
| Intake TeleOp | Testing the intake only | Gamepad 2 D-pad up / down, same as above |

## Autonomous

No buttons. Pick **Shoot + Park Red** or **Shoot + Park Blue** on the Driver Station, or **Drive Forward** as a backup if the shooter or camera is down. Nobody can touch the gamepads during auto. See [AUTO.md](AUTO.md).

## Free buttons

Not used yet, so they're open for new features:

- **Gamepad 1** (driving stuff only): A, B, X, Y, both bumpers, both triggers, D-pad, stick buttons
- **Gamepad 2**: A, B, X, Y, both bumpers, D-pad left/right, sticks

If you change a button in the code, update this file too.
