package org.firstinspires.ftc.teamcode.Biobuzz2026_2027;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static org.firstinspires.ftc.teamcode.OpModeStorage.StopperServo_Normal;
import static org.firstinspires.ftc.teamcode.OpModeStorage.StopperServo_Up;
import static org.firstinspires.ftc.teamcode.OpModeStorage.defIntake;
import static org.firstinspires.ftc.teamcode.OpModeStorage.defLauncher;
import static org.firstinspires.ftc.teamcode.OpModeStorage.intermediate2;
import static org.firstinspires.ftc.teamcode.OpModeStorage.intermediate3;
import static org.firstinspires.ftc.teamcode.OpModeStorage.intermediate4;
import static org.firstinspires.ftc.teamcode.OpModeStorage.launchPoseTop;
import static org.firstinspires.ftc.teamcode.OpModeStorage.parkPoseBtm;
import static org.firstinspires.ftc.teamcode.OpModeStorage.parkPoseTop;
import static org.firstinspires.ftc.teamcode.OpModeStorage.shimForward;
import static org.firstinspires.ftc.teamcode.OpModeStorage.start3Pose;
import static org.firstinspires.ftc.teamcode.OpModeStorage.tLaunchDelay;
import static org.firstinspires.ftc.teamcode.OpModeStorage.tStopperUp;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoController;

import org.firstinspires.ftc.teamcode.OpModeStorage;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "PedroTopMiddleStart (left)")
    public class PedroTopMiddleStartLeft extends OpMode { //  aka Example Auto
        private Follower follower;
        private final PoseFactory p = PoseFactory.degrees();

        long timer1 = 0;
        long timer2 = 0;
        boolean condition1 = false;
        boolean condition2 = false;
        int timesRun = 0;
        double tempDouble = 0;
        double launcher_Speed = defLauncher;
        double intake_Speed = defIntake;

        boolean resetB = false;
        
        int stage = 0;
        String stageName;

        String routineLog = "";

        DcMotorEx Launcher;
        DcMotorEx Intake;

        Servo Stopper;

        ServoController ControlHub_ServoController;
        ServoController ExpansionHub_ServoController;

        // start3 to park paths
        private Path start3ToInter1(){
            return line(start3Pose, launchPoseTop).linear(start3Pose, launchPoseTop);
        }
        private Path inter1ToInter2(){
            return line(launchPoseTop, intermediate2).linear(launchPoseTop, intermediate2);
        }
        private Path inter2ToInter3(){
            return line(intermediate2, intermediate3).linear(intermediate2, intermediate3);
        }
        private Path inter3ToInter4() {
            return line(intermediate3, intermediate4).linear(intermediate3, intermediate4);
        }
        private Path inter4ToPark(){
            return line(intermediate4,parkPoseBtm).linear(intermediate4,parkPoseBtm);
        }
        private Path shimmyForward(){
            return line(launchPoseTop, shimForward).constant(launchPoseTop);
        }
        private Path shimmyBackward(){
            return line(shimForward, launchPoseTop).constant(launchPoseTop);
        }
        // routine that will execute the path(s)
        private Command autoRoutine(){
            return sequential(
                    DDDDDstageUp,
                    follow(follower,start3ToInter1()),
                    DDDDDstageUp,
                    launch2Cmd,
                    DDDDDstageUp,
                    waitMs(1000),
                    intakeOn,
                    DDDDDstageUp,
                    waitMs(400),
                    follow(follower,shimmyForward()),
                    DDDDDstageUp,
                    waitMs(400),
                    follow(follower,shimmyBackward()),
                    DDDDDstageUp,
                    waitMs(300),
                    launch2Cmd,
                    waitMs(3000),
                    DDDDDstageUp,
                    intakeOff,
                    DDDDDstageUp,
                    resetCmd,
                    DDDDDstageUp,
                    follow(follower,inter1ToInter2()),
                    DDDDDstageUp,
                    follow(follower,inter2ToInter3()),
                    DDDDDstageUp,
                    follow(follower,inter3ToInter4()),
                    DDDDDstageUp,
                    follow(follower,inter4ToPark())

            );
        }
        
        private String getStageName(int i) {
            switch (i) {
                case 1:
                    return "start3ToInter1";
                case 2:
                    return "launch2Cmd";
                case 3:
                    return "intakeOn";
                case 4:
                    return "shimmyForward";
                case 5:
                    return "shimmyBackward";
                case 6:
                    return "launch2Cmd2";
                case 7:
                    return "intakeOff";
                case 8:
                    return "resetCmd";
                case 9:
                    return "inter1ToInter2";
                case 10:
                    return "inter2ToInter3";
                case 11:
                    return "inter3ToInter4";
                case 12:
                    return "inter4ToPark";
            }
            return "idk bro :skull_emoji:";
        }

        private void launch2Fnc() {
            tempDouble = OpModeStorage.speedToVelocity(launcher_Speed);
            // What velocity do I need to reach at this speed
            if(timesRun < 2) {
                Launcher.setPower(launcher_Speed);
                if (!condition1 && (System.currentTimeMillis() - timer1 >= tLaunchDelay)) {
                    // Wait for tLaunchDelay ms (to prevent rapid launching if just launched a pollen
                    // [Velocity will stay the same until the pollen launches, but we don't have know how long until the pollen reaches the launcher and slow down the speed]
                    // ), and wait for it to reach target velocity (tempDouble)

                    condition1 = true;
                    timer2 = System.currentTimeMillis();
                } else if (condition1) {
                    Stopper.setPosition(StopperServo_Up);
                    // Lift up gate
                    if (System.currentTimeMillis() - timer2 >= tStopperUp) {
                        // Wait for pollen to get through, then close gate


                        Stopper.setPosition(StopperServo_Normal);

                        condition1 = false;
                        timer1 = System.currentTimeMillis();
                        timesRun++;
                    } else {
                        routineLog = "Waiting for pollen to be launched";
                    }
                } else {
                    routineLog = "Waiting for launcher to get to target speed: " + tempDouble;
                }
            } else if (!(System.currentTimeMillis() - timer1 >= 500)) {
                // Extra time for last pollen to launch
                routineLog = "Waiting for last pollen to fire";
            }
        }

        public void resetFnc() {
            Launcher.setPower(0);
            Intake.setPower(0);
            resetB = true;
        }

        public void runIntake(boolean bool) {
            if(bool) {
                Intake.setPower(intake_Speed);
            } else {
                Intake.setPower(0);
            }
        }

        Command launch2Cmd = infinite
            (this::launch2Fnc)
            .until(() -> timesRun >= 2);
        
        Command resetCmd = infinite
            (this::resetFnc)
            .until(() -> resetB);

        Command intakeOn = Command.build()
                .setStart(() -> {Intake.setPower(intake_Speed);
                    timesRun = 0;} )
                .setDone(() -> {
                    return true;
                });
        
        Command intakeOff = Command.build()
                .setStart(() -> Intake.setPower(0) )
                .setDone(() -> {
                    return true;
                });
        
        Command DDDDDstageUp = Command.build()
                .setStart(() -> stage++ )
                .setDone(() -> {
                    return true;
                });

        @Override
        public void init() {
            Scheduler.reset();

            Launcher = hardwareMap.get(DcMotorEx .class, "Launcher");
            Stopper = hardwareMap.get(Servo.class, "Stopper");
            Intake = hardwareMap.get(DcMotorEx .class, "Intake");

            ControlHub_ServoController = hardwareMap.get(ServoController.class, "Control Hub");
            ExpansionHub_ServoController = hardwareMap.get(ServoController.class, "Expansion Hub");

            Launcher.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

            ControlHub_ServoController.pwmDisable();
            ExpansionHub_ServoController.pwmDisable();

            Launcher.setDirection(DcMotorSimple.Direction.REVERSE);
            Intake.setDirection(DcMotorSimple.Direction.REVERSE);

            follower = Constants.create(hardwareMap);
            follower.setPose(start3Pose);
            follower.update();
        }
        @Override
        public void start() {
            Stopper.setPosition(StopperServo_Normal);

            schedule(autoRoutine());
        }
        @Override
        public void loop() {
            follower.update();
            Scheduler.execute();

            telemetry.addData("X", follower.pose().x());
            telemetry.addData("Y", follower.pose().y());
            telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
            telemetry.addData("Follower Mode", follower.mode());
            telemetry.addData("Stage", stage);
            stageName = getStageName(stage);
            telemetry.addData("Currently", stageName);
            telemetry.update();
        }

        @Override
        public void stop() {
            OpModeStorage.autonomousEndPose = follower.pose(); //saves your position in that file
        }
    }
