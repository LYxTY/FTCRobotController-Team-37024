package org.firstinspires.ftc.teamcode.FlyWheel;

import com.pedropathing.math.Velocity;
import com.qualcomm.hardware.bosch.BNO055IMU;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.teamcode.Subsystems.IntakeMotors;

@TeleOp
public class KpTuner extends OpMode {

    flyWheelmain flywheel = new flyWheelmain();

    public static double kV = 0.0051;

    public double kS = 0.0651;

    public double kP = 0;

    public double goalRPM = 2200;

    double[] increments = {0.000001, 0.00001, 0.0001, 0.001, 0.01};

    int incrementsIdx = 4;

    IntakeMotors im = new IntakeMotors(); // intake

    DcMotorEx intakeMotor;
    DcMotorEx transferMotor;

    @Override
    public void init() {

        flywheel.init(hardwareMap);

        im.setIntakeMotor(hardwareMap);
        intakeMotor = hardwareMap.get(DcMotorEx.class, "intake_motor");
        intakeMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

        transferMotor = hardwareMap.get(DcMotorEx.class, "intake_motor2");
        transferMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        transferMotor.setDirection(DcMotorEx.Direction.FORWARD);

    }

    @Override
    public void loop() {

        if(gamepad1.dpadRightWasPressed() && incrementsIdx < 4){
            incrementsIdx++;
        } else if (gamepad1.dpadLeftWasPressed() && incrementsIdx > 0) {
            incrementsIdx--;
        }

        double currentStep = increments[incrementsIdx];

        // Change Kv
        if (gamepad1.dpadUpWasPressed()){ kP += currentStep; }
        if (gamepad1.dpadDownWasPressed()){kP -= currentStep; }

        if (gamepad1.a){
            goalRPM = 1500;
        }
        else if (gamepad1.b){
            goalRPM = 800;
        }


        double feedForward = (kV * goalRPM) * kS;
        double error = goalRPM - flywheel.getRPM();
        double feedBack = error * kP;


        flywheel.motorPower(feedForward + feedBack);



        if (gamepad1.left_bumper){
            intakeMotor.setVelocity(500);
            transferMotor.setVelocity(500);
        }
        else if(gamepad1.right_bumper){
            intakeMotor.setVelocity(-500);
            transferMotor.setVelocity(-500);
        }
        else {
            intakeMotor.setVelocity(0);
            transferMotor.setVelocity(0);
        }



        telemetry.addData("Current Step", currentStep);
        telemetry.addData("GoalRPM", goalRPM);
        telemetry.addData("kp", "%.6f", kP);
        telemetry.addData("Error", "%.6f", error
        );
        telemetry.addData("RPM", flywheel.getRPM());
        telemetry.addData("Ticks per sec", flywheel.getTicksPerSec());
        telemetry.update();

    }

}
