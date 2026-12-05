package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.pedropathing.tuning.autotune.Procedure;
import com.pedropathing.tuning.autotune.Tuner;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.pedro.procedures.ForesightTuner;
import org.firstinspires.ftc.teamcode.pedro.procedures.MecanumTuner;
import org.firstinspires.ftc.teamcode.pedro.procedures.PinpointTuner;
import org.firstinspires.ftc.teamcode.pedro.procedures.Tests;

public class Constants {
    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }

    //TODO 1 Use http://192.168.43.1:10158/ for all procedures, updates upon reload
    @Tuner
    public static Procedure mecanumTuner() {
        return new MecanumTuner();
    }
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("FrontLeft");
        c.frontRightName.set("FrontRight");
        c.backLeftName.set("BackLeft");
        c.backRightName.set("BackRight");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.REVERSE);

        //TODO 2: Verify these are the right direction using the drivetrainConfig tester
    });

    @Tuner
    public static Procedure tests() {
        return new Tests(hardwareMap -> new Mecanum(hardwareMap, Constants.drivetrainConfig), (hardwareMap -> new PinpointLocalizer(hardwareMap, Constants.localizerConfig)), () -> new Foresight(Constants.foresightConfig));
    }

    //TODO 3 Use the driver hub to verify which port the pinpoint plugs into, then reupload code

    @Tuner
    public static Procedure pinpointTuner() {
        return new PinpointTuner();
    }


    //TODO 4 Copy generated Pinpoint code here to replace old one :

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(2.9340170312115523);
        c.yPodOffset.set(1.495052998460184);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    //TODO 5 Uncomment the below tuner, then reupload code

    @Tuner
    public static Procedure foresightTuner() {
        return new ForesightTuner((hardwareMap) -> new PinpointLocalizer(hardwareMap, Constants.localizerConfig), (hardwareMap) -> new Mecanum(hardwareMap, Constants.drivetrainConfig));
    }




    //TODO 6 Copy generated Foresight code here to replace old one :

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.18811760172983574);
                Controller secondaryTranslationalForward = Controller.proportional(0.06950442724427996);
                Controller primaryTranslationalLateral = Controller.proportional(0.2490495416063554);
                Controller secondaryTranslationalLateral = Controller.proportional(0.09201715089723475);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.022673561634215356));
                c.brake.set(Controller.proportionalFeedforward(0.01927252738908305));

                c.headingFeedback.set(Controller.proportional(5.068611990383002));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.051540546856635186, 0.0023165090334735087));

                c.linearBrakeCoefficients.set(Matrix.diag(0.05732109457461703, 0.046970786631034385));
                c.quadraticBrakeCoefficients.set(Matrix.diag(8.18118121538672E-4, 0.0013715294577233115));

                c.maxAchievableForwardVelocity.set(45.89061447275198);
                c.maxAchievableStrafeVelocity.set(40.23044601588434);
                c.naturalForwardDeceleration.set(35.20767798492602);
                c.naturalStrafeDeceleration.set(52.003147685295204);
            }
    );
}
