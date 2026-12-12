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
| Right trigger (hold) | Spin up the shooter. It runs backwards for a moment first to push pollen off the wheel. Let go to stop it |
| B | Reset the shot counter |

**To shoot:** hold the right trigger and wait for **Shooter at speed** on the Driver Station, then turn the intake on (D-pad up) to push pollen into the flywheel.

## Test OpModes

| OpMode | What it's for | Buttons |
|---|---|---|
| Drivetrain TeleOp | Testing driving only | Same driver buttons as above |
| Intake TeleOp | Testing the intake only | Gamepad 2 D-pad up / down, same as above |
| Shooter TeleOp | Testing and tuning the flywheel only | Gamepad 2: hold right trigger to spin, A toggles it on/off, B resets the shot counter |

## Autonomous

No buttons. Pick **Shoot + Park Red** or **Shoot + Park Blue** on the Driver Station, or **Drive Forward** as a backup if the shooter or camera is down. Nobody can touch the gamepads during auto. See [AUTO.md](AUTO.md).

## Free buttons

Not used yet, so they're open for new features:

- **Gamepad 1** (driving stuff only): A, B, X, Y, both bumpers, both triggers, D-pad, stick buttons
- **Gamepad 2**: A, X, Y, both bumpers, left trigger, D-pad left/right, sticks

If you change a button in the code, update this file too.
