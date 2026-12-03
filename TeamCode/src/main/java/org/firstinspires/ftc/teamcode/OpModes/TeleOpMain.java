package org.firstinspires.ftc.teamcode.OpModes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.FlyWheel.flyWheelmain;
import org.firstinspires.ftc.teamcode.Mechanism.MecanumDriveChasis;
import org.firstinspires.ftc.teamcode.Subsystems.IntakeMotors;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterMain;

@TeleOp(name = "TeleOp Full", group = "TeleOp")
public class TeleOpMain extends LinearOpMode {

   // Declaration zone
    MecanumDriveChasis drive = new MecanumDriveChasis(); // Import Mecanum Drive
    double forward, strafe, rotate; // Mecanum Drive variables
    IMU imu; // Imu declaration
    IntakeMotors im = new IntakeMotors(); // intake


    flyWheelmain flyWheel = new flyWheelmain();

    ShooterMain shooter = new ShooterMain();






    // Intake Variables
    public DcMotorEx intakeMotor;

    public DcMotorEx transferMotor;

    public Servo shooterServo;

    boolean linguritaOn = false;

    boolean shooterOn = false;


    boolean lastBState = false;

    boolean lastXState = false;




    @Override
    public void runOpMode() {
        // Chasis Init
        drive.init(hardwareMap);

        // flywheel init
        flyWheel.init(hardwareMap);

        shooter.init(hardwareMap);




        // Imu init
        imu = hardwareMap.get(IMU.class, "imu");


        // Intake motor init
        im.setIntakeMotor(hardwareMap);
        intakeMotor = hardwareMap.get(DcMotorEx.class, "intake_motor");
        intakeMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

        transferMotor = hardwareMap.get(DcMotorEx.class, "intake_motor2");
        transferMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        transferMotor.setDirection(DcMotorEx.Direction.REVERSE);



        // servo angle

        shooterServo = hardwareMap.get(Servo.class, "shooter_pitch");
        shooterServo.setPosition(0.5);
        shooterServo.scaleRange(-0.1, 1);

        // axon rotation


        // lingurita

        shooter.lingurita2 = hardwareMap.get(Servo.class, "lingura");
        shooter.lingurita2.setPosition(0);





        // *******************************************************


        waitForStart();

        ElapsedTime timer = new ElapsedTime();

        // *******************************************************

        while (opModeIsActive()) {

            // Chasis Movement Loop
            forward = -gamepad1.left_stick_y;
            strafe = gamepad1.left_stick_x;
            rotate = gamepad1.right_stick_x;
            drive.driveFieldRelative(forward, strafe, rotate);


            // IMU reset button
            if (gamepad1.a) {
                imu.resetYaw();
            }


            // Intake motor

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



            // Flywheel Loop
            if (gamepad1.b && !lastBState) {
                shooterOn = !shooterOn;
            }
            lastBState = gamepad1.b;
            if (shooterOn) {
                flyWheel.motorPower(1700);
            } else {
               flyWheel.motorPower(0);
            }


            if (gamepad1.dpadDownWasPressed()) {
                shooterServo.setPosition(0.5);

            }
            if (gamepad1.dpadUpWasPressed()) {
                shooterServo.setPosition(-0.1);

            }


            // axon loop



            telemetry.addData("intakeRPM", im.getRPM());
            telemetry.update();


        }

    }
}
