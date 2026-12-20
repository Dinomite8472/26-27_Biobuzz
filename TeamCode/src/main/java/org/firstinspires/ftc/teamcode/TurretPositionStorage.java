package org.firstinspires.ftc.teamcode;

public class TurretPositionStorage {
    private TurretPositionStorage() {}

    private static double lastKnownAngle = 0.0;
    private static int lastKnownTicks = 0;

    private static boolean hasValidPosition = false;
    private static boolean wasZeroConfirmed = false;

    // Records the latest measured turret position.
    public static void save(
            double angle,
            int encoderTicks,
            boolean zeroConfirmed
    ) {
        lastKnownAngle = angle;
        lastKnownTicks = encoderTicks;

        hasValidPosition = true;
        wasZeroConfirmed = zeroConfirmed;
    }

    public static double getLastKnownAngle() {
        return lastKnownAngle;
    }

    public static int getLastKnownTicks() {
        return lastKnownTicks;
    }

    public static boolean hasValidPosition() {
        return hasValidPosition;
    }

    public static boolean wasZeroConfirmed() {
        return wasZeroConfirmed;
    }

    public static void clear() {
        lastKnownAngle = 0.0;
        lastKnownTicks = 0;

        hasValidPosition = false;
        wasZeroConfirmed = false;
    }
}
