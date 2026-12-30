package org.firstinspires.ftc.teamcode;

public final class TurretConstants {

    private TurretConstants() {}

    // Goal coordinates: Pedro field coordinates, inches.
    public static final double GOAL_LEFT_X = 84.2;
    public static final double GOAL_LEFT_Y = 54.6;

    public static final double GOAL_RIGHT_X = 84.2;
    public static final double GOAL_RIGHT_Y = 86.0;

    public static final double GOAL_HEIGHT = 60;
    public static final double BALL_EXIT_HEIGHT = 10.008;

    // Robot-relative geometry, inches.
    // User convention: +X = left, +Y = forward.
    public static final double TURRET_PIVOT_BACK = 4.25197;
    public static final double TURRET_EXIT_OFFSET = 0.29848;

    // Fixed measured launch angle.
    public static final double LAUNCH_ANGLE =
            Math.toRadians(62.054);

    public static final double GRAVITY = 386.09;

    // Turret limits, clockwise-positive relative to robot forward.
    public static double TURRET_MIN_ANGLE = -60;//-170.0; // deg
    public static double TURRET_MAX_ANGLE = 250;//225.0; // deg

    // 5203 19.2:1 motor.
    public static final double MOTOR_TICKS_PER_OUTPUT_REV = 537.7;

    // External gears: 64T motor gear -> 176T turret gear.
    public static final double DRIVER_GEAR_TEETH = 64.0;
    public static final double DRIVEN_GEAR_TEETH = 176.0;

    public static final double TURRET_TICKS_PER_REV =
            MOTOR_TICKS_PER_OUTPUT_REV
                    * DRIVEN_GEAR_TEETH / DRIVER_GEAR_TEETH;

    public static final double DEGREES_PER_TICK =
            360.0 / TURRET_TICKS_PER_REV;

    // Change to -1 if the turret encoder counts in the opposite direction.
    public static final double TURRET_ENCODER_SIGN = 1.0;

    // Conservative initial turret movement power.
    public static final double TURRET_POWER = 0.7;

    // Aim tolerance.
    public static final double TURRET_TOLERANCE_DEG = 2.0;

    // Numerical ballistic solver.
    public static final double MIN_FLIGHT_TIME = 0.05;
    public static final double MAX_FLIGHT_TIME = 3.0;
    public static final int SOLVER_STEPS = 500;
    public static final int SOLVER_ITERATIONS = 35;

    // Flywheel motor: 5203 1:1, 6000 RPM version.
    // Verify the encoder count convention with the FTC SDK.
    public static final double FLYWHEEL_TICKS_PER_REV = 28.0;

    // IMPORTANT: Calibrate this from actual shots before enabling.
    // Zero intentionally prevents the flywheel from running by accident.
    public static double FLYWHEEL_TARGET_TICKS_PER_SECOND = flywheelRpmToTicksPerSecond(2000);

    public static double flywheelRpmToTicksPerSecond(double rpm) {
        return rpm * FLYWHEEL_TICKS_PER_REV / 60.0;
    }

    public static double flywheelTicksPerSecondToRpm(double ticksPerSecond) {
        return ticksPerSecond * 60.0 / FLYWHEEL_TICKS_PER_REV;
    }

    public static double FLYWHEEL_TOLERANCE_TPS = 50.0;

    // Voltage warning threshold, not an automatic shutdown threshold.
    public static final double LOW_BATTERY_WARNING_VOLTS = 11.0;

    // Preliminary measured calibration data.
    private static final double[] BALL_VELOCITIES = {
            2.931,
            3.523,
            4.095
    };

    private static final double[] FLYWHEEL_RPMS = {
            2000.0,
            2500.0,
            3000.0
    };

    // Returns NaN if the requested speed is outside our tested range.
    public static double ballVelocityToFlywheelRPM(double velocityMetersPerSecond) {

        if (velocityMetersPerSecond < BALL_VELOCITIES[0]
                || velocityMetersPerSecond > BALL_VELOCITIES[2]) {
            return Double.NaN;
        }

        for (int i = 0; i < BALL_VELOCITIES.length - 1; i++) {

            if (velocityMetersPerSecond <= BALL_VELOCITIES[i + 1]) {

                double fraction =
                        (velocityMetersPerSecond - BALL_VELOCITIES[i])
                                / (BALL_VELOCITIES[i + 1] - BALL_VELOCITIES[i]);

                return FLYWHEEL_RPMS[i]
                        + fraction * (FLYWHEEL_RPMS[i + 1] - FLYWHEEL_RPMS[i]);
            }
        }

        return Double.NaN;
    }
}