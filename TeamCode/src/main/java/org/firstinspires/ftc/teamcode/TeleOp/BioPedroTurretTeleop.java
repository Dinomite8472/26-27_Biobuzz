package org.firstinspires.ftc.teamcode.TeleOp;


import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.opMode;
import static org.firstinspires.ftc.teamcode.OpModeStorage.*;
import org.firstinspires.ftc.teamcode.AutoTurret;
import org.firstinspires.ftc.teamcode.FlywheelController;
import org.firstinspires.ftc.teamcode.Functions;
import org.firstinspires.ftc.teamcode.TurretConstants;

import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Light;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoController;

import org.firstinspires.ftc.teamcode.OpModeStorage;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import static org.firstinspires.ftc.teamcode.Functions.*;

@TeleOp(name = "(*New Bot*) Bio-Pedro Teleop")
public class BioPedroTurretTeleop extends OpMode {
    private Follower follower;

    private AutoTurret autoTurret;
    private FlywheelController flywheelController;

    private boolean turretZeroConfirmed = false;

    Pose startPose;

    int scenario = 0;

    DcMotorEx Intake;
    DcMotorEx Outtake;
    DcMotorEx Launcher;
    DcMotorEx TurretMotor;

    Servo Scooper;
    Servo Light1;

    // Red = Something wrong / no pose
    // Orange =
    // Yellow = No Valid Shot
    // Green = safe to start
    // Blue = Turret running & valid shot
    // Indigo = Valid shot
    // Violet = Changing shot
    // White = running light

    ServoController ControlHub_ServoController;
    ServoController ExpansionHub_ServoController;

    double wheel_Speed = 0.75;
    double intake_Speed = defIntake;

    int speedMode = 0;
    int ModeMax = 6;
    int ModeMin = 0;

    boolean doIntake = false;
    boolean doOuttake = false; // Launch the balls into the launcher
    boolean doLauncher = false; // Launch the balls into the goal
    boolean intakeForward = true;

    boolean scooperUp = true;


    boolean autoDrive = false;

    public void init() {
        follower = Constants.create(hardwareMap);

        Intake = hardwareMap.get(DcMotorEx .class, "Intake");
        Outtake = hardwareMap.get(DcMotorEx .class, "Outtake");
        Launcher = hardwareMap.get(DcMotorEx .class, "Launcher");
        Scooper = hardwareMap.get(Servo.class, "Scooper");
        Light1 = hardwareMap.get(Servo.class, "Light1");
        TurretMotor = hardwareMap.get(DcMotorEx.class, "TurretMotor");


        ControlHub_ServoController = hardwareMap.get(ServoController.class, "Control Hub");
        //ExpansionHub_ServoController = hardwareMap.get(ServoController.class, "Expansion Hub");

        Launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        TurretMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        ControlHub_ServoController.pwmDisable();
        //ExpansionHub_ServoController.pwmDisable();

        Intake.setDirection(DcMotorSimple.Direction.REVERSE);
        Outtake.setDirection(DcMotorSimple.Direction.REVERSE);
        Launcher.setDirection(DcMotorSimple.Direction.REVERSE);
        TurretMotor.setDirection(DcMotorSimple.Direction.REVERSE);


        // Create the shooter controllers.
        autoTurret = new AutoTurret(TurretMotor);
        flywheelController = new FlywheelController(Launcher, hardwareMap);

        Light1.setPosition(lightColorToPosition("White"));
    }
    public void init_loop() { // only so I can use gamepad during initialization :p
        if(startPose == null) {

            if (OpModeStorage.autonomousEndPose != null) {
                telemetry.addLine("Saved pose found: Use it? \n[Y] yes, [A] no (discard)");

                if(gamepad1.yWasPressed() || gamepad2.yWasPressed()) {
                    startPose = OpModeStorage.autonomousEndPose;
                    scenario = 1;
                }

                if(gamepad1.aWasPressed() || gamepad2.aWasPressed()) {
                    OpModeStorage.autonomousEndPose = null;
                }
            } else {
                telemetry.addLine("No auto pose found: Please select start position (relative to you) \n[DLeft] Left, [DRight] Right");

                if (gamepad1.dpadLeftWasPressed() || gamepad2.dpadLeftWasPressed()) {
                    startPose = parkPoseBtm;
                    scenario = 2;
                }
                if (gamepad1.dpadRightWasPressed() || gamepad2.dpadRightWasPressed()) {
                    startPose = parkPoseTop;
                    scenario = 3;
                }
                telemetry.update();
            }

            if(startPose != null) {
                if (scenario == 0) {
                    telemetry.addLine("*** No start pose selected!!! ***");
                    telemetry.update();
                    Light1.setPosition(lightColorToPosition("Red"));
                    return;
                } else if (scenario == 1) {
                    telemetry.addLine("Found saved auto pose, starting from: " + startPose.x() + ", " + startPose.y() + " @" + startPose.heading());
                } else if (scenario == 2) {
                    telemetry.addLine("Left selected, starting from: " + startPose.x() + ", " + startPose.y() + " @" + startPose.heading());
                } else if (scenario == 3) {
                    telemetry.addLine("Right selected, starting from: " + startPose.x() + ", " + startPose.y() + " @" + startPose.heading());
                }

                // is this efficient? Nope! Does it work? Heck yeah! - pa173178

                telemetry.addLine("\n***You may now safely start opmode***");

                Light1.setPosition(lightColorToPosition("Green"));
                telemetry.update();
            }


            autoTurret.confirmZero();
            turretZeroConfirmed = true;
        }
    }

    public void start(){
        if(startPose == null) {
            telemetry.addLine("No start pose selected, terminating to prevent crash");
            telemetry.update();
            opMode.requestOpModeStop();
        } else {
            follower.setPose(startPose);
            follower.update();
        }
    }

    public void loop() {
        if(!autoDrive) {
            ManualDrive.driveOrHold(
                    follower,
                    -gamepad1.left_stick_y * wheel_Speed,
                    -gamepad1.left_stick_x * wheel_Speed,
                    (-gamepad1.right_stick_x * wheel_Speed) / 2
            );
        }

        // relocalise button
        if (gamepad1.startWasPressed()) {
            autoDrive = false;
        }

        if (gamepad1.rightBumperWasPressed() && wheel_Speed < 1) {
            wheel_Speed += 0.125;
        }

        //Optional way to change slow mode strength
        if (gamepad1.leftBumperWasPressed() && wheel_Speed > 0) {
            wheel_Speed -= 0.125;
        }

        /*
        if (gamepad1.dpadUpWasPressed() && intake_Speed < 1) {

        }

        //Optional way to change slow mode strength
        if (gamepad1.dpadDownWasPressed() && intake_Speed > 0) {

        }

        if (gamepad1.dpadRightWasPressed() && intake_Speed < 1) {

        }

        //Optional way to change slow mode strength
        if (gamepad1.dpadLeftWasPressed() && intake_Speed > 0) {

        }

         */

        // Select shooting goal.
        if (gamepad2.dpadLeftWasPressed()) {
            autoTurret.selectGoal(AutoTurret.Goal.LEFT);
        }

        if (gamepad2.dpadRightWasPressed()) {
            autoTurret.selectGoal(AutoTurret.Goal.RIGHT);
        }

        // Flywheel toggle.
        if (gamepad2.yWasPressed()) {
            flywheelController.toggle();
        }


        if (gamepad1.xWasPressed()) {
            gamepad2.rumble(1000);
            gamepad2.rumble(1000);
        }

        if (gamepad2.xWasPressed()) {
            doOuttake = !doOuttake;
        }

        if (gamepad2.bWasPressed()) {
            doLauncher = !doLauncher;
        }

        if (gamepad1.yWasPressed()) {
            scooperUp = !scooperUp;
        }

        if (gamepad1.aWasPressed()) {
            intakeForward = !intakeForward;

            if(intakeForward) {
                Intake.setDirection(DcMotorSimple.Direction.REVERSE);
            } else {
                Intake.setDirection(DcMotorSimple.Direction.FORWARD);
            }
        }

        if(gamepad2.rightBumperWasPressed()) {
            speedMode = Functions.clampInt(speedMode+1, ModeMax, ModeMin);
        }
        if(gamepad2.leftBumperWasPressed()) {
            speedMode = Functions.clampInt(speedMode-1, ModeMax, ModeMin);
        }


        if (doLauncher) {

        } else {

        }

        if (doIntake) {
            Intake.setPower(intake_Speed);
        } else {
            Intake.setPower(0);
        }

        if (scooperUp) {
            Scooper.setPosition(ScooperServo_Up);
        } else {
            Scooper.setPosition(ScooperServo_Down);
        }


        follower.update();

        autoTurret.update(follower);

        /*
// Calculate the flywheel target from the turret's shot solution.
        if (autoTurret.hasValidSolution()) {

            // AutoTurret returns inches per second.
            double requiredSpeedInches =
                    autoTurret.getRequiredBallSpeed();

            // Convert inches per second to meters per second.
            double requiredSpeedMeters =
                    requiredSpeedInches / 39.37007874;

            // Find the required flywheel RPM.
            double targetRPM =
                    TurretConstants.ballVelocityToFlywheelRPM(
                            requiredSpeedMeters
                    );

            if (Double.isFinite(targetRPM)) {

                double targetTicksPerSecond =
                        TurretConstants.flywheelRpmToTicksPerSecond(targetRPM);

                flywheelController.setTargetVelocity(targetTicksPerSecond);

            } else {
                // Outside our experimentally calibrated range.
                flywheelController.setTargetVelocity(0);
            }

        } else {
            flywheelController.setTargetVelocity(0);
        }

         */

        // TEMPORARY FLYWHEEL TEST: fixed 2000 RPM
        flywheelController.setTargetVelocity(
                TurretConstants.flywheelRpmToTicksPerSecond(modeGet(speedMode))
        );

        flywheelController.update();

        flywheelController.update();

        if(autoTurret.hasValidSolution()) {
            if(flywheelController.isEnabled()) {
                if(flywheelController.isAtSpeed()){
                    Light1.setPosition(lightColorToPosition("Blue"));
                } else {
                    Light1.setPosition(lightColorToPosition("Violet"));
                }
            } else {
                Light1.setPosition(lightColorToPosition("Indigo"));
            }
        } else {
            Light1.setPosition(lightColorToPosition("Yellow"));
        }

        // Red = Something wrong / no pose
        // Orange =
        // Yellow = No Valid Shot
        // Green = safe to start
        // Blue = Turret running & valid shot
        // Indigo = Valid shot
        // Violet = Charging shot
        // White = running light

        Pose robotPose = follower.pose(); // returns a Pose object

        telemetry.addLine("Robot Position:");
        telemetry.addData("Robot X", robotPose.x());
        telemetry.addData("Robot Y", robotPose.y());
        telemetry.addData("Robot Heading", Math.toDegrees(robotPose.heading()));

        telemetry.addLine("\nWhat is the robot currently doing:");
        telemetry.addData("Follower Mode", follower.mode());

        if (follower.mode() != Follower.Mode.MANUAL) {
            telemetry.addData("Current Path", follower.currentPath());
        }

        telemetry.addLine("\nUseful info:");
        telemetry.addData("Autodrive", autoDrive);
        telemetry.addData("Drivechain speed", wheel_Speed);

        telemetry.addData("Intake speed", intake_Speed);
        telemetry.addData("Launching", doLauncher);
        telemetry.addData("Intaking", doIntake);
        telemetry.addData("Scooper up", scooperUp);

        telemetry.addLine("\n--- TURRET ---");

        telemetry.addData("Selected Goal", autoTurret.getSelectedGoal());
        telemetry.addData("Aimed", autoTurret.isAimed());
        telemetry.addData("Current Turret Angle", "%.2f", autoTurret.getCurrentAngle());
        telemetry.addData("Target Turret Angle", "%.2f", autoTurret.getTargetAngle());
        telemetry.addData("Aim Error", "%.2f", autoTurret.getAimError());
        telemetry.addData("Valid Shot Solution", autoTurret.hasValidSolution());
        telemetry.addData("Estimated Flight Time", "%.3f", autoTurret.getFlightTime());

        telemetry.addLine("\n--- FLYWHEEL ---");

        telemetry.addData("Flywheel Enabled", flywheelController.isEnabled());
        telemetry.addData("Valid Shot Solution", autoTurret.hasValidSolution());
        telemetry.addData("Flywheel Ready", flywheelController.isAtSpeed());
        telemetry.addData("Flywheel Ready", flywheelController.isAtSpeed());
        telemetry.addData("Flywheel Target RPM", TurretConstants.flywheelTicksPerSecondToRpm(flywheelController.getTargetVelocity()));
        telemetry.addData("Flywheel Actual RPM", TurretConstants.flywheelTicksPerSecondToRpm(flywheelController.getCurrentVelocity()));
        telemetry.addData("Flywheel Velocity Ticks", "%.1f", flywheelController.getCurrentVelocity());
        telemetry.addData("Flywheel Target Ticks", "%.1f", flywheelController.getTargetVelocity());
        telemetry.addData("Battery Voltage", "%.2f V", flywheelController.getCurrentVoltage());
        telemetry.addData("Minimum Voltage", "%.2f V", flywheelController.getMinimumVoltage());
        telemetry.addData("Low Battery Warning", flywheelController.isLowVoltage());

        telemetry.addLine("\nOther info:");
        //telemetry.addData("VLauncher", Launcher.getVelocity());
        telemetry.addData("PScoop", Scooper.getPosition());

        telemetry.update();
    }
    @Override
    public void stop() {
        if (autoTurret != null) {
            TurretMotor.setPower(0);
        }

        if (flywheelController != null) {
            flywheelController.stop();
        }

        if (follower != null) {
            OpModeStorage.autonomousEndPose = follower.pose();
        }
    }

    public int modeGet(int n){
        switch (n) {
            case 0:
                return 3000;
            case 1:
                return 3250;
            case 2:
                return 3500;
            case 3:
                return 3750;
            case 4:
                return 4000;
            case 5:
                return 4250;
            case 6:
                return 4500;
        }
        return 0;
    }
}
