package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.subsystems.DrivetrainSubsystem;

import dev.nextftc.core.commands.Command;
import dev.nextftc.core.commands.CommandManager;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;

@Autonomous(name = "DrivetrainAuto")
public class DriveTrainAuto extends NextFTCOpMode{
}

    private static final double DRIVE_POWER = 0.5;
    private static final double DRIVE_SECONDS = 5.0;

    public DriveTrainAuto() {
        addComponents(
                BulkReadComponent.INSTANCE,
                new SubsystemComponent(DrivetrainSubsystem.INSTANCE)
        );
    }

@Override
public void onStartButtonPressed()  {
        CommandManager.INSTANCE.scheduleCommand(new DriveForwardForTime(DRIVE_POWER, DRIVE_SECONDS));
}

private static class DriveForwardForTime extends Command {

        private final double power;
        private final double seconds;
        private final ElapsedTime timer = new ElapsedTime();

        DriveForwardForTime(double power, double seconds)  {
            this.power = power;
            this.seconds = seconds;
            requires(DrivetrainSubsystem.INSTANCE);
        }


@Override
    public void start()  {
            timer.reset();
}

@Override
    public void update()  {
            DrivetrainSubsystem.INSTANCE.setDrivePowers(power, strafe: 0.0, turn: 0.0);
}

@Override
public boolean isDone () {
       return timer.seconds() >= seconds}

    @Override
    public void stop(boolean interrupted) {
            DrivetrainSubsystem.INSTANCE.stop();
    }
}