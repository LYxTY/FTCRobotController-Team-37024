package org.firstinspires.ftc.teamcode.FlyWheel;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad1;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class flyWheelmain {

    private DcMotorEx m1, m2;

    private double encoderCPM = 28; // Must Modify this using our motor encoderCPM (on the motor)

    private double kV = 0.002390, kS = 0.084, kP = 0.000043;
    private double gearRatio = 1; // Modify this based on what gear ratio do we have on motors

    public void init(HardwareMap hwMap){

        m1 = hwMap.get(DcMotorEx.class, "motor1_shooter");
        m1.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        m1.setDirection(DcMotorEx.Direction.REVERSE);
        m2 = hwMap.get(DcMotorEx.class, "motor2_shooter");
        m2.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        m2.setDirection(DcMotorEx.Direction.FORWARD);
    }

    public void motorPower(double power){

        m2.setPower(power);
        m1.setPower(power);
    }

    public void stopMotor(){
        m2.setPower(0);
        m1.setPower(0);
    }

    public void setMotorRPM(double targetRPM)
    {
        // call this every loop
        double error = targetRPM - getRPM();
        double feedForward = (kV + targetRPM) + kS;
        double feedBack = error * kP;
        double power = feedForward + feedBack;

        motorPower(power);
    }
    public Double getTicksPerSec(){
        return m1.getVelocity();
    }


    public double getRPM(){
        return ((getTicksPerSec() / encoderCPM) * 60) / gearRatio;
    }

}
