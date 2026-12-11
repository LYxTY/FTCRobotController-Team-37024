package org.firstinspires.ftc.teamcode.Turret;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.pedro.Constants;

/**
 * TeleOp de test: robotul se conduce normal, iar tureta (Axon 350 de grade)
 * se uita singura spre hive-ul alianței folosind odometria Pinpoint.
 *
 * INIT (inainte de START):
 *   gamepad1 X = alianta ALBASTRA, B = alianta ROSIE
 *   Pune robotul exact pe pozitia de start din TurretConstants
 *   (sau ruleaza Autonomul inainte, daca salveaza pozitia in PoseStorage).
 *
 * In joc:
 *   stick stanga        = fata/spate + stanga/dreapta
 *   stick dreapta X     = rotire robot
 *   Y                   = porneste/opreste tracking-ul (manual = bumpere)
 *   left/right bumper   = roteste tureta manual (doar cu tracking oprit)
 *   dpad stanga/dreapta = corectie fina a tintirii (trim)
 *   dpad jos            = sterge trim-ul
 *   BACK                = reseteaza odometria la pozitia de start
 */
@TeleOp(name = "Turret Tracking (Hive)", group = "Turret")
public class TurretTracking extends OpMode {

    private Follower follower;
    private RobotLocalizer localizer;
    private TurretTargetManager targets;
    private TurretController turret;

    private boolean redAlliance = true;

    // Detectare apasare (doar o data pe apasare)
    private boolean lastY, lastDpadLeft, lastDpadRight, lastDpadDown, lastBack;

    private static final double MANUAL_TURRET_SPEED_DEG = 4.0; // grade pe loop

    @Override
    public void init() {

        follower = Constants.create(hardwareMap);
        localizer = new RobotLocalizer(follower);

        targets = new TurretTargetManager();
        targets.addHives();

        Servo turretServo = hardwareMap.get(Servo.class, TurretConstants.SERVO_NAME);
        turret = new TurretController(turretServo, targets);

        turret.setPivotOffset(TurretConstants.PIVOT_OFFSET_X, TurretConstants.PIVOT_OFFSET_Y);
        turret.setMaxSpeed(TurretConstants.MAX_SPEED_DEG_PER_SEC);
    }

    @Override
    public void init_loop() {

        if (gamepad1.x) redAlliance = false;
        if (gamepad1.b) redAlliance = true;

        telemetry.addData("Alianta (X=albastru, B=rosu)", redAlliance ? "ROSIE" : "ALBASTRA");
        telemetry.addData("Pozitie de start",
                PoseStorage.hasPose() ? "din Autonom: " + PoseStorage.get() : "din TurretConstants");
        telemetry.addLine("Pune robotul EXACT pe pozitia de start inainte de START!");
        telemetry.update();
    }

    @Override
    public void start() {

        targets.selectTarget(redAlliance ? TurretTargetManager.HIVE_RED : TurretTargetManager.HIVE_BLUE);

        if (PoseStorage.hasPose()) {
            follower.setPose(PoseStorage.get());
            PoseStorage.clear(); // folosita o singura data
        } else {
            follower.setPose(getStartPose());
        }
    }

    private Pose getStartPose() {
        if (redAlliance) {
            return new Pose(
                    TurretConstants.RED_START_X,
                    TurretConstants.RED_START_Y,
                    Math.toRadians(TurretConstants.RED_START_HEADING_DEG)
            );
        }
        return new Pose(
                TurretConstants.BLUE_START_X,
                TurretConstants.BLUE_START_Y,
                Math.toRadians(TurretConstants.BLUE_START_HEADING_DEG)
        );
    }

    @Override
    public void loop() {

        // ---------------- CONDUS (robot-centric) ----------------
        // Pedro: forward +, strafe + = stanga, turn + = stanga (CCW)
        follower.manual(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x
        );

        // Odometria PRIMA, apoi tureta
        follower.update();
        localizer.update();

        // ---------------- BUTOANE TURETA ----------------

        if (gamepad1.y && !lastY) {
            turret.setTracking(!turret.isTracking());
        }

        if (!turret.isTracking()) {
            if (gamepad1.left_bumper) turret.addManualAngle(MANUAL_TURRET_SPEED_DEG);
            if (gamepad1.right_bumper) turret.addManualAngle(-MANUAL_TURRET_SPEED_DEG);
        }

        if (gamepad1.dpad_left && !lastDpadLeft) turret.addTrim(TurretConstants.TRIM_STEP_DEG);
        if (gamepad1.dpad_right && !lastDpadRight) turret.addTrim(-TurretConstants.TRIM_STEP_DEG);
        if (gamepad1.dpad_down && !lastDpadDown) turret.resetTrim();

        if (gamepad1.back && !lastBack) {
            follower.setPose(getStartPose());
        }

        lastY = gamepad1.y;
        lastDpadLeft = gamepad1.dpad_left;
        lastDpadRight = gamepad1.dpad_right;
        lastDpadDown = gamepad1.dpad_down;
        lastBack = gamepad1.back;

        // ---------------- TURETA ----------------
        turret.update(localizer);

        // ---------------- TELEMETRIE ----------------
        telemetry.addData("Alianta", redAlliance ? "ROSIE" : "ALBASTRA");
        telemetry.addData("Mod tureta", turret.isTracking() ? "TRACKING HIVE" : "MANUAL");
        telemetry.addData("Robot X / Y (in)", "%.1f / %.1f", localizer.getX(), localizer.getY());
        telemetry.addData("Robot heading (deg)", "%.1f", localizer.getHeadingDegrees());
        telemetry.addData("Distanta la hive (in)", "%.1f", turret.getDistanceToTarget());
        telemetry.addData("Unghi tinta tureta", "%.1f", turret.getTargetAngle());
        telemetry.addData("Unghi comandat", "%.1f", turret.getCurrentAngle());
        telemetry.addData("Trim (deg)", "%.1f", turret.getTrim());
        telemetry.addData("Servo pozitie", "%.3f", turret.getServoPosition());
        if (turret.isTargetOutOfRange()) {
            telemetry.addLine("!! Hive-ul e in spatele turetei (in afara celor 350 de grade) - roteste robotul");
        }
        telemetry.update();
    }
}
