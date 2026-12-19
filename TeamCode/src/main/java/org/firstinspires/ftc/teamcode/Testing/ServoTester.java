package org.firstinspires.ftc.teamcode.Testing;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoController;

import org.firstinspires.ftc.teamcode.Functions;

@TeleOp(name = "Servo Tester", group = "Testing")
public class ServoTester extends LinearOpMode {

    private DcMotor WeeeMotor;

    @Override
    public void runOpMode() {
        boolean testMode;
        double D_Speed = 0.5;
        double halfSpeed = 0.5;
        double wheel_Speed = 1;

        double currentServoPosition = 0;

        int servoMode = 1;
        double servoPos = 0;

        double tuning = 0.1;
        double tuningPi = Math.PI;
        int tuningPiDivisor = 2;

        // 0 = set pos
        // 1 = pos by power
        // 2 = pos by deg
        // 3 = pos by rad



        double Servo_0 = 0;
        double Servo_Min = -1;
        double Servo_Max = 1;

        // Since this does from -1 to 1, this could easily be modeled using a sin function with deg


        float verticalGp1_left;
        float horizontalGp1_left;
        float verticalGp1_right;
        float horizontalGp1_right;

        float verticalGp2_left;
        float horizontalGp2_left;
        float verticalGp2_right;
        float horizontalGp2_right;
        float pivot;

        boolean debugInfo = true;


        Servo tServo = hardwareMap.get(Servo.class, "tServo");

        ServoController ControlHub_ServoController;
        ServoController ExpansionHub_ServoController;

        waitForStart();
        if (opModeIsActive()) {

            ControlHub_ServoController = hardwareMap.get(ServoController.class, "Control Hub");
            ExpansionHub_ServoController = hardwareMap.get(ServoController.class, "Expansion Hub");

            ControlHub_ServoController.pwmDisable();
            ExpansionHub_ServoController.pwmDisable();


            while (opModeIsActive()) {
                telemetry.update();
                //
                // Used for stopping motor and servo movement
                //
                testMode = debugInfo;
                //
                // Used for arm movement
                //
                verticalGp1_left = gamepad1.left_stick_y;
                //
                // Used for wheel movement
                //
                horizontalGp1_left = -gamepad1.left_stick_x;
                //
                // Used for wheel movement
                //
                verticalGp1_right = gamepad1.right_stick_y;
                //
                // Used for wheel movement
                //
                horizontalGp1_right = -gamepad1.right_stick_x;
                //
                // Used for wheel movement
                //
                verticalGp2_left = gamepad2.left_stick_y;
                //
                // Used for wheel movement
                //

                horizontalGp2_left = -gamepad2.left_stick_x;
                //
                // Used for wheel movement
                //
                verticalGp2_right = gamepad2.right_stick_y;
                //
                // Used for wheel movement
                //
                horizontalGp2_right = -gamepad2.right_stick_x;
                //
                // Used for wheel movement
                //
                pivot = gamepad1.left_stick_x;
                //
                // Gamepad 1 commands start
                //
                // Used for Mecanum wheel movement
                //

                if(gamepad1.rightBumperWasPressed()) {
                    servoMode = Functions.clampInt(servoMode+1, 3, 0);
                }
                if(gamepad1.leftBumperWasPressed()) {
                    servoMode = Functions.clampInt(servoMode-1, 3, 0);
                }

                if(gamepad1.dpadRightWasPressed()) {
                    tuning = Functions.clamp(tuning+0.125, 1, -1);
                    tuningPiDivisor = Functions.clampInt(tuningPiDivisor+1, 1, -1);
                }
                if(gamepad1.dpadLeftWasPressed()) {
                    tuning = Functions.clamp(tuning-0.125, 1, -1);
                    tuningPiDivisor = Functions.clampInt(tuningPiDivisor-1, 1, -1);
                }

                if(gamepad1.dpadUpWasPressed()) {
                    if (servoMode == 0) {
                        servoPos = Functions.clamp(servoPos + 0.5, Servo_Max, Servo_Min);
                    }
                    else if (servoMode == 1) {
                        servoPos = Functions.clamp(servoPos + tuning, Servo_Max, Servo_Min);
                    }
                    else if (servoMode == 2) {
                        servoPos = Functions.clamp(servoPos + tuning, Servo_Max, Servo_Min);
                    }
                    else if (servoMode == 3) {
                        servoPos = Functions.clamp(servoPos + (tuningPi/tuningPiDivisor), Servo_Max, Servo_Min);
                    }
                }

                if(gamepad1.dpadDownWasPressed()) {
                    if (servoMode == 0) {
                        servoPos = Functions.clamp(servoPos - 0.5, Servo_Max, Servo_Min);
                    }
                    else if (servoMode == 1) {
                        servoPos = Functions.clamp(servoPos - tuning, Servo_Max, Servo_Min);
                    }
                    else if (servoMode == 2) {
                        servoPos = Functions.clamp(servoPos - tuning, Servo_Max, Servo_Min);
                    }
                    else if (servoMode == 3) {
                        servoPos = Functions.clamp(servoPos - (tuningPi/tuningPiDivisor), Servo_Max, Servo_Min);
                    }
                }


                tServo.setPosition(servoPos);

                    // 0 = set pos
                    // 1 = pos by power
                    // 2 = pos by deg
                    // 3 = pos by rad

                if (debugInfo) {
                    telemetry.addLine("Tester Info:");
                    telemetry.addData("Mode Name", modeName(servoMode));
                    telemetry.addData("Mode", servoMode);
                    telemetry.addData(""+modeName(servoMode), servoPos);
                    telemetry.addData("Tuning", tuning);
                    telemetry.addData("TuningPI", Math.PI + "/" + tuningPiDivisor);


                    telemetry.addLine("\nServos:");
                    telemetry.addData("tServo", tServo.getPosition());


                    telemetry.addLine("\nGamePad1:");
                    telemetry.addData("VerticalGp1_Left", verticalGp1_left);
                    telemetry.addData("HorizontalGp1_left", horizontalGp1_left);
                    telemetry.addData("VerticalGp1_right", verticalGp1_right);
                    telemetry.addData("HorizontalGp1_right", horizontalGp1_right);
                    telemetry.addData("Dpad_up", gamepad1.dpad_up);
                    telemetry.addData("Dpad_down", gamepad1.dpad_down);
                    telemetry.addData("Dpad_left", gamepad1.dpad_left);
                    telemetry.addData("Dpad_right", gamepad1.dpad_right);
                    telemetry.addData("A", gamepad1.a);
                    telemetry.addData("X", gamepad1.x);
                    telemetry.addData("Y", gamepad1.y);
                    telemetry.addData("B", gamepad1.b);
                    telemetry.addData("Left_bumper", gamepad1.left_bumper);
                    telemetry.addData("Right_bumper", gamepad1.right_bumper);


                    telemetry.addLine("\n Ports:");
                    telemetry.addData("tServo", tServo.getPortNumber());
                    //telemetry.addData("Color", Functions.GetColor(this, hardwareMap, telemetry, testMode));
                }

            }
        }
    }
    public String modeName(int n){
        switch (n) {
            case 0:
                return "Set Pose";
            case 1:
                return "Power";
            case 2:
                return "Degrees";
            case 3:
                return "Radians";
        }
        return "idk bro-";
    }
}