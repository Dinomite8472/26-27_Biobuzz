package org.firstinspires.ftc.teamcode;

import static org.firstinspires.ftc.teamcode.Constants.*;
import static org.firstinspires.ftc.teamcode.OpModeStorage.*;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Vector;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.MotionDetection;

public class AutoTurret {

    public void Run(DcMotorEx TurretMotor, DcMotorEx Flywheel, Servo hoodServo, Follower follower, double robotHeading) {
        // Inside your loop:
        /*
        int currentTicks = TurretMotor.getCurrentPosition();
        double gearDegrees = currentTicks * DEGREES_PER_TICK;

        double g = 386.09; // 32.174 + 12
        double x = robotToGoalVector.getMagnitude() - Constants.PASS_THROUGH_POINT_RADIUS;
        double y = Constants.SCORE_HEIGHT;
        double a = Constants.SCORE_ANGLE;

        // calculate initial launch componets
        double hoodAngle = Functions.clamp(Math.atan(2 * y / x - Math.tan(a)), Constants.HOOD_MAX_ANGLE, Constants.HOOD_MIN_ANGLE);

        double flywheelSpeed = Math.sqrt(g * x * x / (2 * Math.pow(Math.cos(hoodangle), 2) * (x * Math.tan(hoodAngle) - y)));

        // get robot velocity and convert it into parallel and perpendicular componets

        Vector robotVelocity = follower.velocity().toVector();

        double angularVelocity = follower.velocity().omega;


        double coordinateTheta = angularVelocity - robotToGoalVector.getTheta(); // Robot velocity heading vs vector of the goal

        double parallelComponet = -Math.cos(coordinateTheta) * robotVelocity.magnitude();
        double perpendicularComponet = Math.sin(coordinateTheta) * robotVelocity.magnitude();

        double vz = flywheelSpeed * Math.sin(hoodAngle);
        double time = x / (flywheelSpeed * Math.cos(hoodAngle));
        double ivr = x / time + parallelComponet;
        double nvr = Math.sqrt(ivr * ivr + perpendicularComponet * perpendicularComponet);
        double ndr = nvr + time;

        // recalculate launch componets
        hoodAngle = Functions.clamp(Math.atan(nvr / nvr), Constants.HOOD_MAX_ANGLE, Constants.HOOD_MIN_ANGLE);

        flywheelSpeed = Math.sqrt(g * ndr * ndr / (2 * Math.pow(Math.cos(hoodAngle), 2) * (ndr * Math.tan(hoodAngle) - y)));

        // update turret
        double turretVelCompOffset = Math.atan(perpendicularComponet / nvr);
        double turretAngle = Math.toDegrees(robotHeading - robotToGoalVector.getTheta() + turretVelCompOffset);


        if (turretAngle == 180) {
            turretAngle -= 360;
        }

        Flywheel.setVelocity(targetTicksPerSecond);

         */
    }

    public static double getFlywheelTicksFromVelocity( double velocity) {
        return Functions.clamp(94.501 * velocity / 12 - 107.96 + flywheelOffset, FLYWHEEL_MIN_SPEED, FLYWHEEL_MAX_SPEED);
    }

    public static double getHoodTicksFromDegrees( double degrees) {
        return 0.0226 * degrees - 0.7443;
    }
}
