package org.firstinspires.ftc.teamcode;

public class TurretConstants {

    public static final double GOAL_LEFT_X = 84.2;
    public static final double GOAL_LEFT_Y = 54.6;

    public static final double GOAL_RIGHT_X = 84.2;
    public static final double GOAL_RIGHT_Y = 86.0;

    public static final double GOAL_HEIGHT = 60.5;
    public static final double BALL_EXIT_HEIGHT = 10.008;

    public static final double TURRET_PIVOT_BACK = 4.25197;
    public static final double TURRET_EXIT_OFFSET = 0.29848;

    public static final double LAUNCH_ANGLE =
            Math.toRadians(62.054);

    public static final double GRAVITY = 386.09;

    public static double TURRET_MIN_ANGLE = -170.0;
    public static double TURRET_MAX_ANGLE = 225.0;

    // Tune these using actual shooting tests.
    public static double FLYWHEEL_MIN_TPS = 0;
    public static double FLYWHEEL_MAX_TPS = 2800;

    // Update after verifying the encoder's actual SDK counts/revolution.
    public static double FLYWHEEL_TICKS_PER_REV = 0;


    /*
    // Turret movement old
    // Constants for goBILDA 312 RPM (537.7 PPR) driving 64T -> 176T
    static final double MOTOR_TICKS_PER_REV = 537.7;
    static final double GEAR_RATIO = 64.0 / 176.0; // Driver / Driven
    static final double DEGREES_PER_TICK = (360.0 / MOTOR_TICKS_PER_REV) * GEAR_RATIO; // ~0.24346


     */

    // Turret motor: goBILDA 5203, 19.2:1
    public static final double MOTOR_TICKS_PER_OUTPUT_REV = 537.7;

    // External gearing: motor gear drives turret gear
    public static final double DRIVER_GEAR_TEETH = 64.0;
    public static final double DRIVEN_GEAR_TEETH = 176.0;

    public static final double GEAR_RATIO =
            DRIVER_GEAR_TEETH / DRIVEN_GEAR_TEETH;

    // Turret output rotation per encoder tick
    public static final double DEGREES_PER_TICK =
            (360.0 / MOTOR_TICKS_PER_OUTPUT_REV) * GEAR_RATIO;

    // Turret encoder ticks per complete revolution
    public static final double TURRET_TICKS_PER_REV =
            360.0 / DEGREES_PER_TICK;
}


