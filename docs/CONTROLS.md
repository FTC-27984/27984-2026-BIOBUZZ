# Controls

- **Gamepad 1 = driver.** Only drives.
- **Gamepad 2 = operator.** Intake and shooting.

## Main TeleOp (use this in matches)

### Driver (gamepad 1)

| Button | What it does |
|---|---|
| Left stick | Drive and strafe |
| Right stick (left/right) | Turn |
| A | Reset "forward" to the way the robot faces right now |
| Left bumper (hold) | Drive relative to the robot instead of the field |

"Forward" on the stick always means **away from the driver**, no matter which way the robot is pointing. If driving starts feeling crooked, point the robot away from you and press **A**.

### Operator (gamepad 2)

| Button | What it does |
|---|---|
| D-pad up | Intake on / off |
| D-pad down | Flip intake direction (keeps running if it was on) |
| Right trigger (hold) | Spin up the shooter. Let go to stop it |
| Left trigger (hold) | Feed pollen into the shooter |

**To shoot:** hold the right trigger, then hold the left trigger too. The robot waits until the shooter is fast enough before feeding, so you can just hold both.

## Before pressing START

Point the robot **away from the driver**. That direction becomes "forward."

## Test OpModes

| OpMode | What it's for | Buttons |
|---|---|---|
| Drivetrain TeleOp | Testing driving only | Same driver buttons as above |
| Intake TeleOp | Testing the intake only | Gamepad 2 D-pad up / down, same as above |

## Autonomous

No buttons. Pick **Shoot + Park Red** or **Shoot + Park Blue** on the Driver Station. Nobody can touch the gamepads during auto. See [AUTO.md](AUTO.md).

## Free buttons

Not used yet, so they're open for new features:

- **Gamepad 1** (driving stuff only): B, X, Y, right bumper, both triggers, D-pad, stick buttons
- **Gamepad 2**: A, B, X, Y, both bumpers, D-pad left/right, sticks

If you change a button in the code, update this file too.
