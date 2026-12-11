package org.firstinspires.ftc.teamcode.Turret;

import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.Servo;

/**
 * Tureta pe servo Axon (350 de grade) care se uita automat spre hive
 * folosind pozitia din odometrie (Pedro + Pinpoint).
 *
 * Unghiul turetei este fata de fata robotului:
 *   0 = in fata, + = spre stanga (CCW), - = spre dreapta (CW).
 */
public class TurretController {

    private final Servo turret;
    private final TurretTargetManager targetManager;

    private double pivotOffsetX = TurretConstants.PIVOT_OFFSET_X;
    private double pivotOffsetY = TurretConstants.PIVOT_OFFSET_Y;
    private double maxSpeed = TurretConstants.MAX_SPEED_DEG_PER_SEC;

    private double targetAngle = 0.0;   // unde ar trebui sa fie tureta
    private double currentAngle = 0.0;  // ce i-am comandat servo-ului
    private double servoPosition = TurretConstants.SERVO_CENTER;

    private double trimDeg = 0.0;       // corectie manuala de la pilot
    private double manualAngle = 0.0;   // folosit cand tracking-ul este oprit

    private double distanceToTarget = 0.0;
    private boolean targetOutOfRange = false;

    private boolean tracking = true;
    private boolean enabled = true;

    private long lastUpdateTime = 0;

    public TurretController(Servo turret, TurretTargetManager targetManager) {

        this.turret = turret;
        this.targetManager = targetManager;

        // Axon are nevoie de 500-2500 us ca sa faca toate cele 350 de grade
        if (turret instanceof PwmControl) {
            ((PwmControl) turret).setPwmRange(new PwmControl.PwmRange(
                    TurretConstants.PWM_LOWER_US,
                    TurretConstants.PWM_UPPER_US
            ));
        }

        turret.setPosition(TurretConstants.SERVO_CENTER);
    }

    // -------------------------------------
    // CONFIGURARE
    // -------------------------------------

    public void setPivotOffset(double x, double y) {
        pivotOffsetX = x;
        pivotOffsetY = y;
    }

    public void setMaxSpeed(double degreesPerSecond) {
        maxSpeed = Math.max(0, degreesPerSecond);
    }

    // -------------------------------------
    // MATEMATICA
    // -------------------------------------

    private static double normalizeAngle(double angle) {
        while (angle > 180) angle -= 360;
        while (angle <= -180) angle += 360;
        return angle;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    /** Unghiul turetei care corespunde unei pozitii de servo. */
    private static double servoToAngle(double position) {
        return (position - TurretConstants.SERVO_CENTER)
                * TurretConstants.SERVO_RANGE_DEG
                / (TurretConstants.SERVO_DIRECTION * TurretConstants.GEAR_RATIO);
    }

    /** Limita minima reala: cea din constante, dar si cat poate servo-ul fizic. */
    public double getMinAngle() {
        double a = Math.min(
                servoToAngle(TurretConstants.SERVO_MIN_POS),
                servoToAngle(TurretConstants.SERVO_MAX_POS));
        return Math.max(TurretConstants.MIN_ANGLE_DEG, a);
    }

    /** Limita maxima reala: cea din constante, dar si cat poate servo-ul fizic. */
    public double getMaxAngle() {
        double a = Math.max(
                servoToAngle(TurretConstants.SERVO_MIN_POS),
                servoToAngle(TurretConstants.SERVO_MAX_POS));
        return Math.min(TurretConstants.MAX_ANGLE_DEG, a);
    }

    /**
     * Alege unghiul final in limitele de 350 de grade.
     * Daca tinta cade in "zona moarta" din spatele turetei (cele 10 grade lipsa),
     * tureta ramane la limita de care este deja mai aproape, ca sa nu se
     * invarta 350 de grade inainte-inapoi cand tinta trece prin spate.
     */
    private double fitInRange(double desired) {
        double min = getMinAngle();
        double max = getMaxAngle();

        targetOutOfRange = desired < min || desired > max;

        if (!targetOutOfRange) {
            return desired;
        }

        double middle = (min + max) / 2.0;
        return currentAngle >= middle ? max : min;
    }

    // -------------------------------------
    // POZITIA PIVOTULUI TURETEI PE TEREN
    // -------------------------------------

    private double getPivotX(double robotX, double robotHeading) {
        return robotX
                + pivotOffsetX * Math.cos(robotHeading)
                - pivotOffsetY * Math.sin(robotHeading);
    }

    private double getPivotY(double robotY, double robotHeading) {
        return robotY
                + pivotOffsetX * Math.sin(robotHeading)
                + pivotOffsetY * Math.cos(robotHeading);
    }

    // -------------------------------------
    // UPDATE (apeleaza in fiecare loop, DUPA follower.update() si localizer.update())
    // -------------------------------------

    public void update(RobotLocalizer localizer) {

        if (!enabled) {
            return;
        }

        long now = System.nanoTime();
        double dt = 0.02;
        if (lastUpdateTime != 0) {
            dt = (now - lastUpdateTime) / 1e9;
        }
        lastUpdateTime = now;

        // Fara salturi mari dupa o pauza
        dt = clamp(dt, 0.0, 0.05);

        TurretTargetManager.Target target = targetManager.getSelectedTarget();

        if (tracking && target != null) {

            double heading = localizer.getHeading();

            double pivotX = getPivotX(localizer.getX(), heading);
            double pivotY = getPivotY(localizer.getY(), heading);

            double dx = target.x - pivotX;
            double dy = target.y - pivotY;

            distanceToTarget = Math.hypot(dx, dy);

            // Unghiul spre hive pe teren
            double fieldAngle = Math.toDegrees(Math.atan2(dy, dx));

            // Unghiul spre hive fata de fata robotului (+ corectia pilotului)
            double relativeAngle = normalizeAngle(
                    fieldAngle - Math.toDegrees(heading) + trimDeg
            );

            targetAngle = fitInRange(relativeAngle);

        } else if (!tracking) {

            targetOutOfRange = false;
            targetAngle = clamp(manualAngle, getMinAngle(), getMaxAngle());

        } else {

            // Tracking pornit dar fara tinta: tureta in centru
            targetOutOfRange = false;
            targetAngle = 0.0;
        }

        // --------------------------------
        // MISCARE LINA
        // --------------------------------

        double difference = targetAngle - currentAngle;

        if (maxSpeed > 0) {
            double maxStep = maxSpeed * dt;
            difference = clamp(difference, -maxStep, maxStep);
        }

        currentAngle += difference;

        // --------------------------------
        // UNGHI -> POZITIE SERVO
        // --------------------------------

        servoPosition = TurretConstants.SERVO_CENTER
                + TurretConstants.SERVO_DIRECTION
                * TurretConstants.GEAR_RATIO
                * currentAngle / TurretConstants.SERVO_RANGE_DEG;

        // Niciodata in zona in care Axon-ul se invarte incontinuu
        servoPosition = clamp(servoPosition,
                TurretConstants.SERVO_MIN_POS,
                TurretConstants.SERVO_MAX_POS);

        turret.setPosition(servoPosition);
    }

    // -------------------------------------
    // CONTROL
    // -------------------------------------

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /** true = urmareste hive-ul cu odometria, false = control manual. */
    public void setTracking(boolean tracking) {
        if (!tracking && this.tracking) {
            manualAngle = currentAngle; // pleaca de unde este acum
        }
        this.tracking = tracking;
    }

    public boolean isTracking() {
        return tracking;
    }

    /** Muta tureta manual (doar cand tracking-ul este oprit). */
    public void addManualAngle(double degrees) {
        manualAngle = clamp(manualAngle + degrees, getMinAngle(), getMaxAngle());
    }

    public void centerManual() {
        manualAngle = 0.0;
    }

    /** Corectie fina a tintirii (daca odometria / coordonatele sunt putin decalate). */
    public void addTrim(double degrees) {
        trimDeg += degrees;
    }

    public void resetTrim() {
        trimDeg = 0.0;
    }

    // -------------------------------------
    // TELEMETRIE
    // -------------------------------------

    public double getTargetAngle() {
        return targetAngle;
    }

    public double getCurrentAngle() {
        return currentAngle;
    }

    public double getServoPosition() {
        return servoPosition;
    }

    public double getTrim() {
        return trimDeg;
    }

    /** Distanta de la pivotul turetei la hive, in inch (utila pentru flywheel). */
    public double getDistanceToTarget() {
        return distanceToTarget;
    }

    /** true cand hive-ul este in cele 10 grade din spate pe care tureta nu le poate atinge. */
    public boolean isTargetOutOfRange() {
        return targetOutOfRange;
    }

    public double getPivotOffsetX() {
        return pivotOffsetX;
    }

    public double getPivotOffsetY() {
        return pivotOffsetY;
    }
}
