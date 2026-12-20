package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

public class AutoTurret {

    public enum Goal {
        LEFT,
        RIGHT
    }

    private final DcMotorEx turretMotor;

    private Goal selectedGoal = Goal.LEFT;

    private boolean zeroConfirmed = false;
    private boolean validSolution = false;

    private double targetAngle = 0;
    private double flightTime = 0;
    private double requiredBallSpeed = 0;
    private double aimError = 0;

    public AutoTurret(DcMotorEx turretMotor) {
        this.turretMotor = turretMotor;

        turretMotor.setZeroPowerBehavior(
                DcMotor.ZeroPowerBehavior.BRAKE
        );

        turretMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        turretMotor.setPower(0);
    }

    public void selectGoal(Goal goal) {
        selectedGoal = goal;
    }

    public Goal getSelectedGoal() {
        return selectedGoal;
    }

    // Call only after physically aligning the turret's reference marks.
    public void confirmZero() {
        turretMotor.setPower(0);

        turretMotor.setMode(
                DcMotor.RunMode.STOP_AND_RESET_ENCODER
        );

        turretMotor.setMode(
                DcMotor.RunMode.RUN_USING_ENCODER
        );

        zeroConfirmed = true;
    }

    public boolean isZeroConfirmed() {
        return zeroConfirmed;
    }

    private double getCurrentTurretAngle() {
        return turretMotor.getCurrentPosition()
                * TurretConstants.DEGREES_PER_TICK
                * TurretConstants.TURRET_ENCODER_SIGN;
    }

    private double getGoalX() {
        return selectedGoal == Goal.LEFT
                ? TurretConstants.GOAL_LEFT_X
                : TurretConstants.GOAL_RIGHT_X;
    }

    private double getGoalY() {
        return selectedGoal == Goal.LEFT
                ? TurretConstants.GOAL_LEFT_Y
                : TurretConstants.GOAL_RIGHT_Y;
    }

    private static class ShotSolution {
        double angle;
        double speed;
        double time;

        ShotSolution(double angle, double speed, double time) {
            this.angle = angle;
            this.speed = speed;
            this.time = time;
        }
    }

    /*
     * Finds a flight time satisfying the fixed launch angle.
     *
     * The required ball velocity relative to the muzzle is:
     *
     * vx = target displacement / time - muzzle field velocity
     * vz = (height difference + 0.5 * gravity * time^2) / time
     *
     * The fixed launch-angle condition is:
     *
     * vz = horizontal speed * tan(launch angle)
     */
    private ShotSolution solveShot(
            double dx,
            double dy,
            double dz,
            double muzzleVx,
            double muzzleVy
    ) {
        double angle = TurretConstants.LAUNCH_ANGLE;
        double tanAngle = Math.tan(angle);

        double bestError = Double.POSITIVE_INFINITY;
        ShotSolution best = null;

        double previousTime = 0;
        double previousError = 0;
        boolean havePrevious = false;

        for (int i = 0; i <= TurretConstants.SOLVER_STEPS; i++) {

            double t = TurretConstants.MIN_FLIGHT_TIME
                    + (TurretConstants.MAX_FLIGHT_TIME
                    - TurretConstants.MIN_FLIGHT_TIME)
                    * i / TurretConstants.SOLVER_STEPS;

            double vx = dx / t - muzzleVx;
            double vy = dy / t - muzzleVy;

            double horizontalSpeed = Math.hypot(vx, vy);

            double vz = (dz + 0.5
                    * TurretConstants.GRAVITY * t * t) / t;

            double error = vz - horizontalSpeed * tanAngle;

            if (Math.abs(error) < bestError) {
                bestError = Math.abs(error);
                best = new ShotSolution(
                        0,
                        Math.hypot(horizontalSpeed, vz),
                        t
                );
            }

            if (havePrevious
                    && Math.signum(error) != Math.signum(previousError)) {

                double low = previousTime;
                double high = t;
                double lowError = previousError;

                for (int j = 0;
                     j < TurretConstants.SOLVER_ITERATIONS;
                     j++) {

                    double mid = (low + high) / 2.0;

                    double midVx = dx / mid - muzzleVx;
                    double midVy = dy / mid - muzzleVy;

                    double midHorizontal = Math.hypot(
                            midVx, midVy
                    );

                    double midVz = (dz + 0.5
                            * TurretConstants.GRAVITY * mid * mid) / mid;

                    double midError =
                            midVz - midHorizontal * tanAngle;

                    if (Math.signum(midError) == Math.signum(lowError)) {
                        low = mid;
                        lowError = midError;
                    } else {
                        high = mid;
                    }
                }

                double solvedTime = (low + high) / 2.0;

                double solvedVx =
                        dx / solvedTime - muzzleVx;

                double solvedVy =
                        dy / solvedTime - muzzleVy;

                double solvedHorizontal = Math.hypot(
                        solvedVx, solvedVy
                );

                double solvedVz = (dz + 0.5
                        * TurretConstants.GRAVITY
                        * solvedTime * solvedTime) / solvedTime;

                double fieldDirection = Math.atan2(
                        solvedVy, solvedVx
                );

                double solvedSpeed = Math.hypot(
                        solvedHorizontal, solvedVz
                );

                return new ShotSolution(
                        fieldDirection,
                        solvedSpeed,
                        solvedTime
                );
            }

            previousTime = t;
            previousError = error;
            havePrevious = true;
        }

        // Do not accept an approximate solution as a valid shot.
        return null;
    }

    public void update(Follower follower) {

        if (!zeroConfirmed) {
            turretMotor.setPower(0);
            validSolution = false;
            return;
        }

        Pose pose = follower.pose();

        double heading = pose.heading();

        // Pedro world-frame velocity, in inches per second.
        double robotVx = follower.velocity().vx;
        double robotVy = follower.velocity().vy;
        double omega = follower.velocity().omega;

        double currentAngle = getCurrentTurretAngle();
        double theta = Math.toRadians(currentAngle);

        /*
         * Robot-relative muzzle position:
         * X = left, Y = forward.
         *
         * The turret angle is clockwise-positive.
         */
        double muzzleLeft =
                -TurretConstants.TURRET_EXIT_OFFSET
                        * Math.sin(theta);

        double muzzleForward =
                -TurretConstants.TURRET_PIVOT_BACK
                        + TurretConstants.TURRET_EXIT_OFFSET
                        * Math.cos(theta);

        // Transform robot-relative muzzle offset into field coordinates.
        double muzzleFieldX =
                muzzleForward * Math.cos(heading)
                        - muzzleLeft * Math.sin(heading);

        double muzzleFieldY =
                muzzleForward * Math.sin(heading)
                        + muzzleLeft * Math.cos(heading);

        double muzzleX = pose.x() + muzzleFieldX;
        double muzzleY = pose.y() + muzzleFieldY;

        // Muzzle velocity = robot velocity + omega cross muzzle offset.
        double muzzleVx = robotVx - omega * muzzleFieldY;
        double muzzleVy = robotVy + omega * muzzleFieldX;

        double dx = getGoalX() - muzzleX;
        double dy = getGoalY() - muzzleY;

        double dz = TurretConstants.GOAL_HEIGHT
                - TurretConstants.BALL_EXIT_HEIGHT;

        ShotSolution solution = solveShot(
                dx, dy, dz, muzzleVx, muzzleVy
        );

        if (solution == null) {
            validSolution = false;
            turretMotor.setPower(0);
            return;
        }

        /*
         * Convert desired field direction to robot-relative
         * forward and left components.
         */
        double desiredForward =
                Math.cos(solution.angle) * Math.cos(heading)
                        + Math.sin(solution.angle) * Math.sin(heading);

        double desiredLeft =
                -Math.cos(solution.angle) * Math.sin(heading)
                        + Math.sin(solution.angle) * Math.cos(heading);

        // Clockwise-positive angle from robot-forward.
        double desiredAngle = Math.toDegrees(
                Math.atan2(-desiredLeft, desiredForward)
        );

        /*
         * Choose an equivalent angle that is physically reachable.
         * Do not wrap blindly into [-180, 180].
         */
        double current = currentAngle;
        double chosenAngle = Double.NaN;
        double shortestTravel = Double.POSITIVE_INFINITY;

        for (int k = -2; k <= 2; k++) {

            double candidate = desiredAngle + 360.0 * k;

            if (candidate < TurretConstants.TURRET_MIN_ANGLE
                    || candidate > TurretConstants.TURRET_MAX_ANGLE) {
                continue;
            }

            double travel = Math.abs(candidate - current);

            if (travel < shortestTravel) {
                shortestTravel = travel;
                chosenAngle = candidate;
            }
        }

        if (Double.isNaN(chosenAngle)) {
            validSolution = false;
            turretMotor.setPower(0);
            return;
        }

        targetAngle = chosenAngle;
        flightTime = solution.time;
        requiredBallSpeed = solution.speed;

        aimError = targetAngle - current;

        int targetTicks = (int) Math.round(
                targetAngle
                        / TurretConstants.DEGREES_PER_TICK
                        / TurretConstants.TURRET_ENCODER_SIGN
        );

        turretMotor.setTargetPosition(targetTicks);
        turretMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        turretMotor.setPower(TurretConstants.TURRET_POWER);

        validSolution = true;
    }

    public boolean isAimed() {
        return zeroConfirmed
                && validSolution
                && Math.abs(aimError)
                <= TurretConstants.TURRET_TOLERANCE_DEG;
    }

    public boolean hasValidSolution() {
        return validSolution;
    }

    public double getTargetAngle() {
        return targetAngle;
    }

    public double getCurrentAngle() {
        return getCurrentTurretAngle();
    }

    public double getAimError() {
        return aimError;
    }

    public double getFlightTime() {
        return flightTime;
    }

    public double getRequiredBallSpeed() {
        return requiredBallSpeed;
    }

    public int getCurrentTicks() {
        return turretMotor.getCurrentPosition();
    }
}