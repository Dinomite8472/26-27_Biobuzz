package org.firstinspires.ftc.teamcode.HiddenUnsorted;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import static org.firstinspires.ftc.teamcode.OpModeStorage.*;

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

@Autonomous(name = "PedroTopMiddleStart")
    public class PedroTopMiddleStartOld extends OpMode { //  aka Example Auto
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
            return line(intermediate2, oldIntermediate3).linear(intermediate2, oldIntermediate3);
        }
        private Path inter3ToPark(){
            return line(oldIntermediate3, parkPoseBtm).linear(oldIntermediate3, parkPoseBtm);
        }
        // routine that will execute the path(s)
        private Command autoRoutine(){
            return sequential(
                    follow(follower,start3ToInter1()),
                    launchAllCmd,
                    follow(follower,inter1ToInter2()),
                    follow(follower,inter2ToInter3()),
                    follow(follower,inter3ToPark())

            );
        }

        private void launchAllFnc() {
            tempDouble = OpModeStorage.speedToVelocity(launcher_Speed);

            Intake.setPower(intake_Speed);
            // What velocity do I need to reach at this speed
            if(timesRun < 3) {
                Launcher.setPower(launcher_Speed);
                if (!condition1 && Launcher.getVelocity() >= tempDouble && (System.currentTimeMillis() - timer1 >= tLaunchDelay)) {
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
            Intake.setPower(intake_Speed);
            resetB = true;
        }

        Command launchAllCmd = infinite
                (this::launchAllFnc)
                .until(() -> timesRun >= 3);
        Command resetCmd = infinite
            (this::resetFnc)
            .until(() -> resetB);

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
            telemetry.update();
        }

        @Override
        public void stop() {
            OpModeStorage.autonomousEndPose = follower.pose(); //saves your position in that file
        }
    }
