package org.firstinspires.ftc.teamcode.subsystems;

import org.firstinspires.ftc.teamcode.config.TuningConfig;

import dev.nextftc.core.commands.Command;
import dev.nextftc.core.commands.utility.InstantCommand;
import dev.nextftc.core.subsystems.Subsystem;
import dev.nextftc.ftc.ActiveOpMode;
import dev.nextftc.hardware.impl.ServoEx;

/**
 * Indexer: one REV Smart Robot Servo that holds game pieces back from the flywheel
 * and lets them through when the driver asks to feed.
 *
 * It only feeds while the shooter is at speed. If the flywheel slows down (for
 * example right after a shot), the indexer goes back to holding until it recovers,
 * so pieces are never fed into a slow wheel.
 *
 * The servo is driven by position, which works in either Smart Robot Servo mode:
 * - Standard (angle) mode: hold and feed are two angles, e.g. blocking and open.
 * - Continuous mode: 0.5 is stopped and 1.0 (or 0.0) spins, so set hold = 0.5 and
 *   feed = 1.0 (or 0.0 if it spins the wrong way).
 */
public class IndexerSubsystem implements Subsystem {

    public static final IndexerSubsystem INSTANCE = new IndexerSubsystem();

    private final ServoEx servo = new ServoEx("indexer");

    private boolean feedRequested = false;
    private boolean feeding = false;

    private IndexerSubsystem() {
    }

    @Override
    public void initialize() {
        feedRequested = false;
        feeding = false;
        servo.setPosition(TuningConfig.INDEXER_HOLD_POSITION);
    }

    @Override
    public void periodic() {
        feeding = feedRequested && ShooterSubsystem.INSTANCE.isAtSpeed();
        servo.setPosition(feeding ? TuningConfig.INDEXER_FEED_POSITION : TuningConfig.INDEXER_HOLD_POSITION);

        ActiveOpMode.telemetry().addData("Indexer feed requested", feedRequested);
        ActiveOpMode.telemetry().addData("Indexer feeding", feeding);
    }

    /** Starts feeding as soon as (and only while) the shooter is at speed. */
    public Command startFeeding() {
        return new InstantCommand(() -> feedRequested = true)
                .requires(this)
                .named("Start Feeding");
    }

    public Command stopFeeding() {
        return new InstantCommand(() -> feedRequested = false)
                .requires(this)
                .named("Stop Feeding");
    }
}
