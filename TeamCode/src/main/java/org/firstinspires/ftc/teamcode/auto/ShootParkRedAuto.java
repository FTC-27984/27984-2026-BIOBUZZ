package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/** Shoot and park from the red start, aiming at whichever red CELL is facing up. */
@Autonomous(name = "Shoot + Park Red", preselectTeleOp = "Main TeleOp")
public class ShootParkRedAuto extends ShootParkAuto {

    public ShootParkRedAuto() {
        super(true);
    }
}
