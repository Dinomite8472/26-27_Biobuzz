package org.firstinspires.ftc.teamcode.Biobuzz2026_2027;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static org.firstinspires.ftc.teamcode.Functions.lightColorToPosition;
import static org.firstinspires.ftc.teamcode.OpModeStorage.*;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoController;

import org.firstinspires.ftc.teamcode.AutoTurret;
import org.firstinspires.ftc.teamcode.FlywheelController;
import org.firstinspires.ftc.teamcode.OpModeStorage;
import org.firstinspires.ftc.teamcode.TurretConstants;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import static org.firstinspires.ftc.teamcode.Biobuzz2026_2027.AutoPaths.*;

@Autonomous(name = "Bio Top-Right (Launch)")
public class BioTopRightLaunch extends OpMode { //  aka Example Auto
    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees();

    private AutoTurret autoTurret;
    private FlywheelController flywheelController;

    double intake_Speed = defIntake;
    double outtake_Speed = defOuttake;

    double launcherRPM = 0;

    boolean topOrRightPark = true;
    boolean parkConfirmed = false;
    boolean sideBlue = true;
    boolean sideConfirmed = false;
    boolean hasWaitTime = false;
    boolean waitConfirmed = false;
    boolean waitTimeConfirmed = false;
    int waitTime = 0;

    int maxWaitTime = 0;

    DcMotorEx Intake;
    DcMotorEx Outtake;
    DcMotorEx TurretMotor;
    DcMotorEx Launcher;

    Servo Light1;

    ServoController ControlHub_ServoController;
    ServoController ExpansionHub_ServoController;

    int timesRun = 0;



    // routine that will execute the path(s)
    private Command autoRoutine(){
        return sequential(
                waitMs(waitTime),
                follow(follower, start3ToLaunch()),
                intakeOn,
                launchCmd,
                waitMs(3000),
                intakeOff,
                follow(follower,launchToInter1()),
                follow(follower,inter1ToInter2(topOrRightPark)),
                follow(follower, inter2ToPark(topOrRightPark))
        );
    }

    private void launch2Fnc() {

    }


    public void runIntake(boolean bool) {
        if(bool) {
            Intake.setPower(intake_Speed);
        } else {
            Intake.setPower(0);
        }
    }

    Command launchCmd = infinite
            (this::launch2Fnc)
            .until(() -> timesRun >= 2);


    Command intakeOn = Command.build()
            .setStart(() -> Intake.setPower(intake_Speed))
            .setDone(() -> true);

    Command intakeOff = Command.build()
            .setStart(() -> Intake.setPower(0) )
            .setDone(() -> true);

    @Override
    public void init() {
        Scheduler.reset();

        Intake = hardwareMap.get(DcMotorEx .class, "Intake");
        Outtake = hardwareMap.get(DcMotorEx .class, "Outtake");

        Light1 = hardwareMap.get(Servo.class, "Light1");

        ControlHub_ServoController = hardwareMap.get(ServoController.class, "Control Hub");
        ExpansionHub_ServoController = hardwareMap.get(ServoController.class, "Expansion Hub");


        ControlHub_ServoController.pwmEnable();
        ExpansionHub_ServoController.pwmEnable();

        Intake.setDirection(DcMotorSimple.Direction.FORWARD);
        Outtake.setDirection(DcMotorSimple.Direction.FORWARD);

        Intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        Outtake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        Light1.setPosition(lightColorToPosition("White"));

        autoTurret = new AutoTurret(TurretMotor);
        flywheelController = new FlywheelController(Launcher, hardwareMap);


        follower = Constants.create(hardwareMap);
        follower.setPose(start3Pose);
        follower.update();
    }
    public void init_loop() {

        if(!sideConfirmed) {
            telemetry.addLine("Which side are you on:\n[X] Blue, [B] Red");
            telemetry.update();

            if (gamepad1.xWasPressed() || gamepad2.xWasPressed()) {
                sideBlue = true;
                Light1.setPosition(lightColorToPosition("Blue"));
            }

            if (gamepad1.bWasPressed() || gamepad2.bWasPressed()) {
                sideBlue = false;
                Light1.setPosition(lightColorToPosition("Red"));
            }
        } else if (!parkConfirmed) {
            telemetry.addLine("Which side would you like to park on (relative to you): \n[DLeft] Left, [DRight] Right");
            telemetry.update();

            if (gamepad1.dpadLeftWasPressed() || gamepad2.dpadLeftWasPressed()) {
                topOrRightPark = false;
            }
            if (gamepad1.dpadRightWasPressed() || gamepad2.dpadRightWasPressed()) {
                topOrRightPark = true;
            }
        } else if (!waitConfirmed) {
            telemetry.addLine("Add wait time?:\n[Y] Yes, [A] No");
            telemetry.update();

            if(gamepad1.xWasPressed() || gamepad2.xWasPressed()) {
                hasWaitTime = true;
            }

            if(gamepad1.bWasPressed() || gamepad2.bWasPressed()) {
                hasWaitTime = false;
            }
        } else if (hasWaitTime && !waitTimeConfirmed) {
            telemetry.addLine("Add wait time?:\n[Y] Yes, [A] No");
            telemetry.update();
        } else {


            // is this efficient? Nope! Does it work? Heck yeah! - pa173178

            telemetry.addLine("***You may now safely start opmode***");
            telemetry.addLine("\nSettings:\n");

            if (sideBlue) {
                telemetry.addLine("Starting as blue");
            } else {
                telemetry.addLine("Starting as red");
            }

            if (topOrRightPark) {
                telemetry.addLine("Parking on right side");
            } else {
                telemetry.addLine("Parking on left side");
            }


            Light1.setPosition(lightColorToPosition("Green"));
            telemetry.update();
            autoTurret.confirmZero();
        }
    }
    @Override
    public void start() {
        schedule(autoRoutine());
    }
    @Override
    public void loop() {
        follower.update();
        autoTurret.update(follower);
        Scheduler.execute();
        flywheelController.setTargetVelocity(
                TurretConstants.flywheelRpmToTicksPerSecond(launcherRPM)
        ); //TODO Either have this at a set distance & speed, or get the auto speed working inside the launchCmd.
        flywheelController.update();


        if(autoTurret.hasValidSolution()) {
            if(flywheelController.isEnabled()) {
                if(flywheelController.isAtSpeed()){
                    //currentlyLaunching = true;
                    Light1.setPosition(lightColorToPosition("Blue"));
                    Outtake.setPower(outtake_Speed);
                    Intake.setPower(intake_Speed);
                } else {
                    Light1.setPosition(lightColorToPosition("Violet"));

                }
            } else {
                Light1.setPosition(lightColorToPosition("Indigo"));
                //currentlyLaunching = false;
            }
        } else {
            Light1.setPosition(lightColorToPosition("Yellow"));
            //currentlyLaunching = false;
        }

        // Red = Something wrong / no pose
        // Orange =
        // Yellow = No Valid Shot
        // Green = safe to start
        // Blue = Turret running & valid shot
        // Indigo = Valid shot
        // Violet = Charging shot
        // White = running light

        telemetry.addData("X", follower.pose().x());
        telemetry.addData("Y", follower.pose().y());
        telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
        telemetry.addData("Follower Mode", follower.mode());
        telemetry.update();
    }

    @Override
    public void stop() {
        OpModeStorage.autonomousEndPose = follower.pose(); //saves your position in that file
    }
}
