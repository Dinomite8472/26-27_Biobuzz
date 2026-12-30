package org.firstinspires.ftc.teamcode;
//Make sure this matches your file location

import static com.pedropathing.api.Paths.line;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import java.util.List;

public class OpModeStorage {
    public static Pose autonomousEndPose;

    // Why do we put our speed and time constants in the opMode class and
    //not the constants class? Who knows! - Patrick Adams 12/5/2026

    public static final List<Integer> BlueRight = List.of(42, 43, 44, 45);
    public static final List<Integer> BlueLeft = List.of(38, 39, 40, 41);
    public static final List<Integer> RedRight = List.of(34, 35, 36, 37);
    public static final List<Integer> RedLeft = List.of(30, 31, 32, 33);

    public static final int requiredMatches = 3; // # of April tags that must be the same before you launch

    public static final double defLauncher = 0.7187 ; // Power
    public static final double defIntake = 0.55; // Power
    public static final double defOuttake = 0.65; // Power

    public static final double StopperServo_Normal = 0.425; // Position
    public static final double StopperServo_Up = 0.35; // Position

    public static final double ScooperServo_Down = 0.425; // Position
    public static final double ScooperServo_Up = 0.35; // Position

    public static final int tLaunchDelay = 1500; // ms

    public static double speedToVelocity(double targetPower) {
        return Math.round(2369.63*targetPower - 10.26); // Motor Encoder velocity
    }

    /*
        Velocity vs Power (6,000 rpm Gobilda motor (D-Shaft)):

        2360, 1
        2060, 0.875
        1840, 0.7812
        1760, 0.75
        1480, 0.625
        1180, 0.5
        880, 0.375
        580, 0.25
        280, 0.125
        140, 0.0625

        Best fit: ~y = 0.000422007x + 0.004329, so x = 2369.63(y)−10.26
     */

    public static final int tStopperUp = 2500; // ms

    public static final PoseFactory p = PoseFactory.degrees();
    // Park Pose
    public static final Pose parkPoseBtm = p.of(132, 22, 180);
    public static final Pose parkPoseTop = p.of(132, 47.5, 180);

    public static final Pose launchPoseLeft = p.of(83, 23, 90);
    public static final Pose launchPoseRight = p.of(87, 122, 270);
    // start1 to park poses
    public static final Pose start1Pose = p.of(132, 9, 90);
    //start2 to park poses
    public static final Pose start2Pose = p.of(134.7,78.2,90);
    //start3 to park poses
    public static final Pose start3Pose = p.of(79.6,135.5,270);

    public static final Pose start4Pose = p.of(79.6,9,90);


    public static final Pose launchPoseTop = p.of(83,127.5,270);

    public static final Pose launchPoseBottom = p.of(83,17,90);

    public static final Pose shimForwardTop = p.of(85,126.5,270);

    public static final Pose shimForwardBtm = p.of(85,18,90);


    public static final Pose intermediate1 = p.of(118,117,0);
    public static final Pose intermediate2Left = p.of(118,22,270);
    public static final Pose intermediate2Right = p.of(118,47.5,270);
    public static final Pose intermediate4 = p.of(127,72,180);

    public static final Pose intermediate5 = p.of(107, 28, 180);
    public static final Pose intermediate6 = p.of(107, 50, 180);







}