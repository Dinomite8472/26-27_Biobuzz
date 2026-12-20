package org.firstinspires.ftc.teamcode.TeleOp;


import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.opMode;
import static org.firstinspires.ftc.teamcode.OpModeStorage.*;
import org.firstinspires.ftc.teamcode.AutoTurret;
import org.firstinspires.ftc.teamcode.FlywheelController;
import org.firstinspires.ftc.teamcode.TurretConstants;

import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoController;

import org.firstinspires.ftc.teamcode.OpModeStorage;
import org.firstinspires.ftc.teamcode.TurretPositionStorage;
import org.firstinspires.ftc.teamcode.pedro.Constants;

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

    ServoController ControlHub_ServoController;
    ServoController ExpansionHub_ServoController;

    double wheel_Speed = 0.75;
    double intake_Speed = defIntake;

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
                    return;
                } else if (scenario == 1) {
                    telemetry.addLine("Found saved auto pose, starting from: " + startPose.x() + ", " + startPose.y() + " @" + startPose.heading());
                } else if (scenario == 2) {
                    telemetry.addLine("Left selected, starting from: " + startPose.x() + ", " + startPose.y() + " @" + startPose.heading());
                } else if (scenario == 3) {
                    telemetry.addLine("Right selected, starting from: " + startPose.x() + ", " + startPose.y() + " @" + startPose.heading());
                }

                // is this efficient? Nope! Does it work? Heck yeah! - pa173178


                if (TurretPositionStorage.hasValidPosition()) {

                    telemetry.addLine("Previous turret position:");

                    telemetry.addData(
                            "Last Known Angle",
                            "%.2f degrees",
                            TurretPositionStorage.getLastKnownAngle()
                    );

                    telemetry.addData(
                            "Last Known Encoder Ticks",
                            TurretPositionStorage.getLastKnownTicks()
                    );
                }

                telemetry.addLine("\n***You may now safely start opmode***");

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

        // Aim independently of flywheel state.
        autoTurret.update(follower);

        if (autoTurret.isZeroConfirmed()) {
            TurretPositionStorage.save(
                    autoTurret.getCurrentAngle(),
                    autoTurret.getCurrentTicks(),
                    true
            );
        }

        // Run or stop the flywheel independently.
        flywheelController.update();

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
        telemetry.addData("Flywheel Velocity", "%.1f", flywheelController.getCurrentVelocity());
        telemetry.addData("Flywheel Target", "%.1f", flywheelController.getTargetVelocity());
        telemetry.addData("Flywheel Target Configured", TurretConstants.FLYWHEEL_TARGET_TICKS_PER_SECOND > 0);
        telemetry.addData("Flywheel Ready", flywheelController.isAtSpeed());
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
        if (autoTurret != null
                && autoTurret.isZeroConfirmed()) {

            TurretPositionStorage.save(
                    autoTurret.getCurrentAngle(),
                    autoTurret.getCurrentTicks(),
                    true
            );

            TurretMotor.setPower(0);
        }

        if (flywheelController != null) {
            flywheelController.stop();
        }

        if (follower != null) {
            OpModeStorage.autonomousEndPose = follower.pose();
        }
    }
}
