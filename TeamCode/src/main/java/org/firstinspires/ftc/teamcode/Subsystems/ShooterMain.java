package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoImplEx;

public class ShooterMain {

    public Servo lingurita2;
    public Servo axonShooter;

    public void init(HardwareMap hwMap){


        lingurita2 = hwMap.get(Servo.class, "lingura");

    }

}
