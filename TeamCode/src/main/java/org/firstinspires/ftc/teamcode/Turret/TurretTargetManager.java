package org.firstinspires.ftc.teamcode.Turret;

import java.util.HashMap;
import java.util.Map;

/** Lista de tinte pe teren (ex. HIVE_RED, HIVE_BLUE) si tinta selectata. */
public class TurretTargetManager {

    public static final String HIVE_RED = "HIVE_RED";
    public static final String HIVE_BLUE = "HIVE_BLUE";

    public static class Target {

        public final String name;
        public final double x;
        public final double y;

        public Target(String name, double x, double y) {
            this.name = name;
            this.x = x;
            this.y = y;
        }
    }

    private final Map<String, Target> targets = new HashMap<>();

    private Target selectedTarget;

    /** Adauga cele doua hive-uri din TurretConstants. */
    public void addHives() {
        addTarget(HIVE_RED, TurretConstants.HIVE_RED_X, TurretConstants.HIVE_RED_Y);
        addTarget(HIVE_BLUE, TurretConstants.HIVE_BLUE_X, TurretConstants.HIVE_BLUE_Y);
    }

    public void addTarget(String name, double x, double y) {
        Target target = new Target(name, x, y);
        targets.put(name, target);

        if (selectedTarget != null && selectedTarget.name.equals(name)) {
            selectedTarget = target;
        }
    }

    public boolean selectTarget(String name) {

        Target target = targets.get(name);

        if (target == null) {
            return false;
        }

        selectedTarget = target;
        return true;
    }

    public void removeTarget(String name) {

        targets.remove(name);

        if (selectedTarget != null && selectedTarget.name.equals(name)) {
            selectedTarget = null;
        }
    }

    public Target getSelectedTarget() {
        return selectedTarget;
    }

    public boolean hasTarget() {
        return selectedTarget != null;
    }

    public void clearSelection() {
        selectedTarget = null;
    }
}
