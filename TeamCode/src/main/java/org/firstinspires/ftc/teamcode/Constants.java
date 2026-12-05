package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;

public class Constants {
    public static final PoseFactory p = PoseFactory.degrees();
    //public static Pose GOAL_POS_RED_LEFT = p.of(x, y);
    //public static Pose GOAL_POS_RED_RIGHT = p.of(x, y);
    //public static Pose GOAL_POS_BLUE_LEFT = p.of(x, y);
    //public static Pose GOAL_POS_BLUE_RIGHT = p.of(x, y);
    public static double SCORE_HEIGHT = 32; //in
    public static double SCORE_ANGLE = Math.toRadians(-30); // rad
    public static double PASS_THROUGH_POINT = 22;
    public static double PASS_THROUGH_POINT_RADIUS = 22;
    public static double HOOD_MIN_ANGLE = Math.toRadians(-30); // rad
    public static double HOOD_MAX_ANGLE = Math.toRadians(-30); // rad
    public static double FLYWHEEL_MAX_SPEED = 100;
    public static double FLYWHEEL_MIN_SPEED = 100;
    public static double flywheelOffset = 0;

    // Constants for goBILDA 312 RPM (537.7 PPR) driving 64T -> 176T
    static final double MOTOR_TICKS_PER_REV = 537.7;
    static final double GEAR_RATIO = 64.0 / 176.0; // Driver / Driven
    static final double DEGREES_PER_TICK = (360.0 / MOTOR_TICKS_PER_REV) * GEAR_RATIO; // ~0.24346

}


