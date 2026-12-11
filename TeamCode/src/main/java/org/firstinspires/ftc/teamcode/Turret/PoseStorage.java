package org.firstinspires.ftc.teamcode.Turret;

import com.pedropathing.math.Pose;

/**
 * Pastreaza pozitia robotului intre Autonom si TeleOp.
 *
 * In Autonom, la final (in stop()):
 *     PoseStorage.save(follower.pose());
 *
 * In TeleOp, tureta foloseste pozitia salvata in loc de pozitia de start.
 * Se pastreaza cat timp aplicatia Robot Controller nu este repornita.
 */
public class PoseStorage {

    private static Pose lastPose = null;

    public static void save(Pose pose) {
        lastPose = pose;
    }

    public static boolean hasPose() {
        return lastPose != null;
    }

    public static Pose get() {
        return lastPose;
    }

    public static void clear() {
        lastPose = null;
    }
}
