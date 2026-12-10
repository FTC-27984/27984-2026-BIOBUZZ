package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;

import dev.nextftc.core.commands.Command;
import dev.nextftc.core.commands.utility.InstantCommand;
import dev.nextftc.core.subsystems.Subsystem;
import dev.nextftc.ftc.ActiveOpMode;
import dev.nextftc.hardware.controllable.Controllable;
import dev.nextftc.hardware.impl.MotorEx;
import dev.nextftc.hardware.impl.VoltageCompensatingMotor;

public class IntakeSubsystem implements Subsystem {

    public static final IntakeSubsystem INSTANCE = new IntakeSubsystem();

    private static final double INTAKE_POWER = 1;

    private final MotorEx intakeMotor = new MotorEx("intake");
    private Controllable intake;

    private boolean running = false;
    private boolean reversed = false;

    private IntakeSubsystem() {}

    @Override
    public void initialize() {
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intake = new VoltageCompensatingMotor(intakeMotor);
        running = false;
        reversed = false;
        // MotorEx skips a write that's within 0.01 of the last power it sent, and this
        // singleton keeps that value between OpModes. If the last OpMode stopped with the
        // intake running, turning it on again could be skipped. Writing 0 resets it.
        intake.setPower(0.0);
    }

    @Override
    public void periodic() {
        ActiveOpMode.telemetry().addData("Gamepad 2 Dpad Up Pressed", ActiveOpMode.gamepad2().dpad_up);
        ActiveOpMode.telemetry().addData("Gamepad 2 Dpad Down Pressed", ActiveOpMode.gamepad2().dpad_down);
        ActiveOpMode.telemetry().addData("Intake Running", running);
        ActiveOpMode.telemetry().addData("Intake Reversed", reversed);
        ActiveOpMode.telemetry().addData("Intake Power", intakeMotor.getPower());
    }

    /** On if off, off if on. Keeps the current direction. */
    public Command toggle() {
        return new InstantCommand(() -> {
            running = !running;
            applyPower();
        });
    }

    /** Runs the intake forward, e.g. to feed pieces into the shooter in an auto. */
    public Command start() {
        return new InstantCommand(() -> {
            running = true;
            reversed = false;
            applyPower();
        });
    }

    public Command stop() {
        return new InstantCommand(() -> {
            running = false;
            applyPower();
        });
    }

    /** Flips direction. If the intake is running it changes direction immediately and keeps running. */
    public Command reverse() {
        return new InstantCommand(() -> {
            reversed = !reversed;
            applyPower();
        });
    }

    private void applyPower() {
        double power = !running ? 0.0 : (reversed ? -INTAKE_POWER : INTAKE_POWER);
        intake.setPower(power);
    }
}