package org.firstinspires.ftc.teamcode.Turret;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.pedro.Constants;

/**
 * TEST pentru tureta - fara tracking. Verifica separat:
 *   1) servo-ul: se misca in pozitia ceruta si se OPRESTE acolo?
 *   2) odometria: X / Y / heading se schimba cand misti robotul cu mana?
 *
 * Butoane (gamepad1):
 *   A = SERVO_CENTER     X = SERVO_MIN_POS     B = SERVO_MAX_POS
 *   dpad sus / jos       = +0.01 / -0.01
 *   bumper dreapta/stanga = +0.10 / -0.10
 */
@TeleOp(name = "Turret Servo Test", group = "Turret")
public class TurretServoTest extends OpMode {

    private Servo servo;
    private Follower follower;

    private double position = TurretConstants.SERVO_CENTER;

    private boolean lastUp, lastDown, lastRb, lastLb;

    @Override
    public void init() {
        servo = hardwareMap.get(Servo.class, TurretConstants.SERVO_NAME);

        if (servo instanceof PwmControl) {
            ((PwmControl) servo).setPwmRange(new PwmControl.PwmRange(
                    TurretConstants.PWM_LOWER_US,
                    TurretConstants.PWM_UPPER_US
            ));
        }

        follower = Constants.create(hardwareMap);
        follower.setPose(new Pose(0, 0, 0));
    }

    @Override
    public void loop() {

        if (gamepad1.a) position = TurretConstants.SERVO_CENTER;
        if (gamepad1.x) position = TurretConstants.SERVO_MIN_POS;
        if (gamepad1.b) position = TurretConstants.SERVO_MAX_POS;

        if (gamepad1.dpad_up && !lastUp) position += 0.01;
        if (gamepad1.dpad_down && !lastDown) position -= 0.01;
        if (gamepad1.right_bumper && !lastRb) position += 0.10;
        if (gamepad1.left_bumper && !lastLb) position -= 0.10;

        lastUp = gamepad1.dpad_up;
        lastDown = gamepad1.dpad_down;
        lastRb = gamepad1.right_bumper;
        lastLb = gamepad1.left_bumper;

        position = Math.max(0.0, Math.min(1.0, position));
        servo.setPosition(position);

        follower.update();
        Pose pose = follower.pose();

        double angle = (position - TurretConstants.SERVO_CENTER)
                * TurretConstants.SERVO_RANGE_DEG
                / (TurretConstants.SERVO_DIRECTION * TurretConstants.GEAR_RATIO);

        telemetry.addData("Servo pozitie", "%.2f", position);
        telemetry.addData("Unghi tureta asteptat (deg)", "%.1f", angle);
        telemetry.addData("Limite setate (X / B)", "%.2f / %.2f",
                TurretConstants.SERVO_MIN_POS, TurretConstants.SERVO_MAX_POS);
        telemetry.addLine("Dpad sus/jos: cauta ultima pozitie la care servo-ul SE OPRESTE.");
        telemetry.addLine("Daca incepe sa se invarta, apasa A si noteaza pozitia de dinainte.");
        telemetry.addLine();
        telemetry.addData("Odometrie X / Y", "%.1f / %.1f", pose.x(), pose.y());
        telemetry.addData("Odometrie heading (deg)", "%.1f", Math.toDegrees(pose.heading()));
        telemetry.addLine("Roteste robotul cu mana: heading TREBUIE sa se schimbe.");
        telemetry.update();
    }
}
