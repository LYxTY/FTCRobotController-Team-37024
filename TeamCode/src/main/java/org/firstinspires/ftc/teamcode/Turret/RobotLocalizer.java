package org.firstinspires.ftc.teamcode.Turret;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;

/**
 * Citeste pozitia robotului din odometria Pedro (Pinpoint).
 * Apeleaza follower.update() inainte de update().
 */
public class RobotLocalizer {

    private final Follower follower;

    private double x;
    private double y;
    private double heading; // radiani

    public RobotLocalizer(Follower follower) {
        this.follower = follower;
    }

    public void update() {
        Pose pose = follower.pose();

        x = pose.x();
        y = pose.y();
        heading = pose.heading();
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    /** Heading in radiani. */
    public double getHeading() {
        return heading;
    }

    public double getHeadingDegrees() {
        return Math.toDegrees(heading);
    }
}
