# Panels Setup

Panels is a web dashboard for the robot. From a laptop's browser you can change tuning numbers live, see telemetry, graph values (useful for PID tuning), and start OpModes.

## What's already done

- **Dependency:** `TeamCode/build.gradle` has `implementation "com.bylazar:fullpanels:1.0.6"`, and the Panels maven repo is in `build.dependencies.gradle`.
- **Configurables:** [`TuningConfig.java`](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/TuningConfig.java) is marked `@Configurable`, so every `public static` number and boolean in it shows up in Panels.
- **Telemetry:** [`MainTeleOp`](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/teleop/MainTeleOp.java) and [`ShootParkAuto`](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/auto/ShootParkAuto.java) send their telemetry to Panels as well as the Driver Station (see below).

## Telemetry in Panels

Panels does **not** automatically show normal FTC telemetry. Our subsystems write to `ActiveOpMode.telemetry()`, which only goes to the Driver Station. To also send it to Panels, an OpMode swaps in a joined telemetry in `onInit()`:

```java
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;

@Override
public void onInit() {
    // Send telemetry to both the Driver Station and Panels.
    telemetry = new JoinedTelemetry(PanelsTelemetry.INSTANCE.getFtcTelemetry(), telemetry);
}

@Override
public void onUpdate() {
    // Subsystems only add lines; the OpMode sends them once per loop.
    telemetry.update();
}
```

`MainTeleOp` and `ShootParkAuto` already do this. Add the same lines to any new OpMode you want to watch in Panels.

## Connecting

1. Turn on the robot and wait for the Control Hub WiFi to come up.
2. Connect your laptop to the **robot's WiFi network** (the same one the Driver Station uses). The laptop has no internet while connected; that's normal.
3. Open a browser and go to **http://192.168.43.1:8001**

If the page doesn't load, see Troubleshooting below.

## Changing tuning values (Configurables)

1. Open the **Configurables** panel.
2. Find **TuningConfig** and expand it.
3. Change a value and press Enter. It takes effect right away, even while an OpMode is running.

Things to know:

- **Changes are lost when the robot restarts or you redeploy code.** Panels edits the value in memory only. When you find a good value, **copy it into `TuningConfig.java`** and commit it.
- **Enums can't be edited** (for example `HUB_LOGO_FACING_DIRECTION`). Change those in code.
- Values read when a command is created (like the `AUTO_*` distances in `ShootParkAuto`) only update the **next time you run the OpMode**. Values read every loop (like the shooter PID gains) update immediately.

## Telemetry and graphs

In any OpMode with the `JoinedTelemetry` line:

- The **Telemetry** panel shows the same lines as the Driver Station.
- The **Graph** panel can plot any numeric telemetry value over time. Good things to graph:
  - `Shooter velocity (tps)` against `Shooter target (tps)` when tuning the shooter PID
  - `Heading (deg)` when tuning turns
  - `Forward (in)` / `Strafe (in)` when tuning auto drives

## Other useful panels

- **OpMode control:** start and stop OpModes from the browser. Handy for quick tests, but use the Driver Station for anything match-like.
- **Gamepad:** drive with a controller plugged into the laptop.
- **Battery:** shows battery voltage. Note it in your test logs.

## Troubleshooting

| Problem | Fix |
|---------|-----|
| Page won't load | Check the laptop is on the robot's WiFi, not school or home WiFi. Make sure the URL is `http://` (not `https://`) and port `8001`. |
| Page loads but is empty or stale | Refresh the page. Restart the robot app from the Driver Station if needed. |
| TuningConfig doesn't appear | Make sure the class still has `@Configurable` and the fields are `public static` (not `final`). Redeploy. |
| Telemetry panel is empty | Add the `JoinedTelemetry` line to that OpMode's `onInit()` (see above). |
| Telemetry is empty everywhere, even on the Driver Station | The OpMode is missing `telemetry.update()` in `onUpdate()` (see above). |
| Value changed but robot didn't change | It may only be read when the OpMode starts. Stop and re-run the OpMode. |
| Good values disappeared | The robot restarted. Copy values into `TuningConfig.java` once they work. |

## At competitions

Use Panels in the pits and on practice fields only. Don't have a laptop connected to the robot's WiFi during matches.
