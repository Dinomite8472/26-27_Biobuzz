package org.firstinspires.ftc.teamcode;
//Make sure this matches your file location

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;

public class OpModeStorage {
    public static Pose autonomousEndPose;

    public static final double defLauncher = 0.7187 ;//0.2812;
    public static final double defIntake = 1;

    public static final double StopperServo_Normal = 0.55;
    public static final double StopperServo_Up = 0.45;

    public static final int tLaunchDelay = 1500;

    public static double speedToVelocity(double speed) {
        return Math.round(2369.63*speed - 10.26);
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

    public static final int tStopperUp = 230;

    public static final PoseFactory p = PoseFactory.degrees();
    // Park Pose
    public static final Pose parkPoseBtm = p.of(132, 22, 180);
    public static final Pose parkPoseTop = p.of(132, 47.5, 180);

    public static final Pose launchPoseLeft = p.of(83, 23, 90);
    public static final Pose launchPoseRight = p.of(87, 122, 270);
    // start1 to park poses
    public static final Pose start1Pose = p.of(132, 9, 90);
    //start2 to park poses
    public static final Pose start2Pose = p.of(134.7,78.2,89.7);
    //start3 to park poses
    public static final Pose start3Pose = p.of(83,135.5,270);


    public static final Pose launchPoseTop = p.of(83,127.5,270);

    public static final Pose shimForward = p.of(85,123.5,270);


    public static final Pose intermediate1 = p.of(118,117,0);
    public static final Pose intermediate2Left = p.of(118,22,270);
    public static final Pose intermediate2Right = p.of(118,47.5,270);
    public static final Pose intermediate4 = p.of(127,72,180);


}