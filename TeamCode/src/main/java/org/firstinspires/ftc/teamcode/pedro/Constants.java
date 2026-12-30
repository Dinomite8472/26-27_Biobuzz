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
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);

        //TODO 2: Verify these are the right direction using the drivetrainConfig tester
    });

    //bl
    //br
    //fl
    //fr

    // pinpoint I2C Bus 1 Expansion hub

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
        c.xPodOffset.set(-5.849369079109252);
        c.yPodOffset.set(-6.605907650444452);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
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
                Controller primaryTranslationalForward = Controller.proportional(0.19588920200871765);
                Controller secondaryTranslationalForward = Controller.proportional(0.07237582588634282);
                Controller primaryTranslationalLateral = Controller.proportional(0.22784779168908198);
                Controller secondaryTranslationalLateral = Controller.proportional(0.08418367082399376);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.01550845963294364));
                c.brake.set(Controller.proportionalFeedforward(0.013182190688002094));

                c.headingFeedback.set(Controller.proportional(3.211396430211352));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.043297685056520284, 0.0058881126841261525));

                c.linearBrakeCoefficients.set(Matrix.diag(0.07885512462525779, 0.05774671187159441));
                c.quadraticBrakeCoefficients.set(Matrix.diag(7.562150699087294E-4, 0.001477832505350335));

                c.maxAchievableForwardVelocity.set(65.69969309627916);
                c.maxAchievableStrafeVelocity.set(55.23838936285564);
                c.naturalForwardDeceleration.set(28.319410010244933);
                c.naturalStrafeDeceleration.set(49.81593063817451);
            }
    );
}
