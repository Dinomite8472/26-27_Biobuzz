package org.firstinspires.ftc.teamcode.Biobuzz2026_2027;

import static com.pedropathing.api.Paths.line;

import com.pedropathing.paths.Path;

import static org.firstinspires.ftc.teamcode.OpModeStorage.*;

public class AutoPaths {
    // Top Middle Launch
    public static Path start3ToLaunch(){
        return line(start3Pose, launchPoseTop).linear(start3Pose, launchPoseTop);
    }
    public static Path launchToInter1(){
        return line(launchPoseTop, intermediate1).linear(launchPoseTop, intermediate1);
    }
    public static Path inter1ToInter2(boolean topRight){
        if(topRight) {
            return line(intermediate1, intermediate2Right).linear(intermediate1, intermediate2Right);
        }
        return line(intermediate1, intermediate2Left).linear(intermediate1, intermediate2Left);
    }
    public static Path inter2ToPark(boolean topRight) {
        if(topRight){
            return line(intermediate2Right, parkPoseTop).constant(parkPoseTop);
        }
        return line(intermediate2Right, parkPoseBtm).constant(parkPoseBtm);
    }

    // Middle (right) Start

    public static Path start2ToParkRight(){
        return line(start2Pose, parkPoseTop).linear(start2Pose, parkPoseTop);
    }

    // Bottom (left) Start

    public static Path start1ToParkLeft(){
        return line(start1Pose, parkPoseBtm).linear(start1Pose, parkPoseBtm);
    }


    // Bottom Middle Launch

    public static Path start4ToLaunch(){
        return line(start4Pose, launchPoseBottom).linear(start4Pose, launchPoseBottom);
    }
    public static Path launchToPark(){
        return line(launchPoseBottom, parkPoseBtm).constant(parkPoseBtm);
    }
}
