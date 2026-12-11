package org.firstinspires.ftc.teamcode.Turret;

/**
 * TOATE valorile care trebuie reglate pentru tureta, intr-un singur loc.
 *
 * Coordonatele sunt in sistemul Pedro Pathing:
 *   - in inch, terenul are 144 x 144
 *   - (0, 0) este coltul terenului, X si Y cresc spre interior
 *   - heading 0 = robotul se uita spre +X, unghiul creste in sens trigonometric (CCW)
 */
public class TurretConstants {

    // ------------------------------------------------------------------
    // HARDWARE
    // ------------------------------------------------------------------

    /** Numele servo-ului din configuratia Robot Controller (la fel ca in TeleOpMain). */
    public static String SERVO_NAME = "turret_servo";

    /**
     * Cate grade se roteste servo-ul Axon intre pozitia 0.0 si 1.0.
     * Axon-ul trebuie programat cu Axon Programmer pe 350 de grade.
     */
    public static double SERVO_RANGE_DEG = 350.0;

    /**
     * Plaja PWM pentru Axon (in microsecunde). Axon foloseste 500-2500 us.
     * Plaja implicita FTC (600-2400) ar da doar ~315 grade si unghiuri gresite.
     */
    public static double PWM_LOWER_US = 500;
    public static double PWM_UPPER_US = 2500;

    /** Pozitia servo-ului cand tureta se uita fix in fata robotului. */
    public static double SERVO_CENTER = 0.5;

    /**
     * Cea mai mica / cea mai mare pozitie la care servo-ul inca SE OPRESTE.
     * Peste capatul plajei, Axon-ul cade in zona moarta a senzorului si se
     * invarte incontinuu. Gaseste valorile cu OpMode-ul "Turret Servo Test"
     * (dpad sus/jos din 0.01 in 0.01) si lasa ~0.01 margine de siguranta.
     * Codul nu trimite niciodata servo-ul in afara acestor valori.
     */
    public static double SERVO_MIN_POS = 0.0;
    public static double SERVO_MAX_POS = 0.50; // masurat: de la 0.52 se invarte incontinuu

    /** +1 sau -1. Schimba semnul daca tureta se roteste in sens invers. */
    public static double SERVO_DIRECTION = 1.0;

    /**
     * Grade servo / grade tureta. 1.0 daca servo-ul este montat direct pe tureta.
     * Exemplu: angrenaj 2:1 (servo-ul face 2 ture pentru o tura a turetei) -> 2.0
     */
    public static double GEAR_RATIO = 1.0;

    // ------------------------------------------------------------------
    // LIMITE TURETA (350 de grade in total)
    // ------------------------------------------------------------------

    /** Unghi tureta fata de fata robotului, in grade. -175..+175 = 350 de grade. */
    public static double MIN_ANGLE_DEG = -175.0;
    public static double MAX_ANGLE_DEG = 175.0;

    /** Viteza maxima comandata a turetei, grade/secunda. 0 = fara limita. */
    public static double MAX_SPEED_DEG_PER_SEC = 720.0;

    /** Pas de corectie manuala (dpad stanga/dreapta), in grade. */
    public static double TRIM_STEP_DEG = 1.0;

    // ------------------------------------------------------------------
    // MONTARE TURETA PE ROBOT (fata de centrul robotului, in inch)
    // ------------------------------------------------------------------

    /** + = in fata centrului robotului, - = in spate. */
    public static double PIVOT_OFFSET_X = -4.0;
    /** + = in stanga centrului robotului, - = in dreapta. */
    public static double PIVOT_OFFSET_Y = 0.0;

    // ------------------------------------------------------------------
    // HIVE (BioBuzz) - coordonate pe teren, in inch, sistem Pedro
    // ------------------------------------------------------------------
    //
    // !!! VALORI DE PROBA - TREBUIE INLOCUITE !!!
    // Ia centrul hive-ului din Field CAD / Competition Manual BioBuzz si
    // transforma-l in coordonate Pedro (0..144). Verifica apoi pe teren:
    // pune robotul in mai multe locuri si uita-te daca tureta "tine" hive-ul.

    public static double HIVE_RED_X = 132.0;
    public static double HIVE_RED_Y = 132.0;

    public static double HIVE_BLUE_X = 12.0;
    public static double HIVE_BLUE_Y = 132.0;

    // ------------------------------------------------------------------
    // POZITII DE START (folosite cand TeleOp-ul nu primeste pozitia din Autonom)
    // ------------------------------------------------------------------
    // Pune robotul EXACT aici inainte de INIT, altfel odometria e decalata.

    public static double RED_START_X = 24.0;
    public static double RED_START_Y = 24.0;
    public static double RED_START_HEADING_DEG = 0.0;

    public static double BLUE_START_X = 120.0;
    public static double BLUE_START_Y = 24.0;
    public static double BLUE_START_HEADING_DEG = 180.0;
}
