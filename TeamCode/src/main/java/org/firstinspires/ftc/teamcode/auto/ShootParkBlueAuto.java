package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/** Shoot and park from the blue start, aiming at whichever blue CELL is facing up. */
@Autonomous(name = "Shoot + Park Blue", preselectTeleOp = "Main TeleOp")
public class ShootParkBlueAuto extends ShootParkAuto {

    public ShootParkBlueAuto() {
        super(false);
    }
}
