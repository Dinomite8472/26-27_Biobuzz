package org.firstinspires.ftc.teamcode.Testing;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.Functions;

@TeleOp(name = "Turret Motion (Manual)", group = "Testing")
public class TurretMotionManual extends LinearOpMode {

    private DcMotorEx WeeeMotor;
    private DcMotorEx TurretMotor;
    /**
     * This function is executed when this OpMode is selected from the Driver Station.
     */
    @Override
    public void runOpMode() {
        boolean testMode;
        double D_Speed = 0.5;
        double halfSpeed = 0.5;
        double arm_SpeedLeft = 0.5;
        double arm_SpeedRight = 0.3;
        double wheel_Speed = 1;

        double current_speed = 0;
        int tuningDivisor = 2;
        double tuning = 0;
        boolean motorReversed = false;
        boolean runMotor = false;

        int motorMax = 1;
        int motorMin = -1;
        int tuningMax = 64;

        double Servo_Stop;
        double Servo_Intake;
        double Servo_Outtake;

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


        WeeeMotor = hardwareMap.get(DcMotorEx.class, "Launcher");
        TurretMotor = hardwareMap.get(DcMotorEx.class, "WeeeMotor");

        waitForStart();
        if (opModeIsActive()) {


            WeeeMotor.setDirection(DcMotor.Direction.FORWARD);
            TurretMotor.setDirection(DcMotor.Direction.FORWARD);


            WeeeMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

            TurretMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

            WeeeMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            TurretMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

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

                TurretMotor.setPower(horizontalGp1_right);

                if(gamepad1.xWasPressed()) {
                    runMotor = !runMotor;
                }

                if(gamepad1.aWasPressed()) {
                    motorReversed = !motorReversed;
                    if(motorReversed) {
                        WeeeMotor.setDirection(DcMotorSimple.Direction.REVERSE);
                    } else {
                        WeeeMotor.setDirection(DcMotorSimple.Direction.FORWARD);
                    }
                }

                if (gamepad1.dpadLeftWasPressed()) {
                    tuningDivisor = Functions.clampInt(tuningDivisor*2, tuningMax, 2);
                }

                if (gamepad1.dpadRightWasPressed()) {
                    tuningDivisor = Functions.clampInt(tuningDivisor/2, tuningMax, 2);
                }

                if (gamepad1.dpadUpWasPressed()) {
                    current_speed = Functions.clamp(current_speed + 1.0 / tuningDivisor, motorMax, motorMin);
                }

                if (gamepad1.dpadDownWasPressed()) {
                    current_speed = Functions.clamp(current_speed - 1.0 / tuningDivisor, motorMax, motorMin);
                }

                if(runMotor) {
                    WeeeMotor.setPower(current_speed);
                } else {
                    WeeeMotor.setPower(0);
                }

                if (debugInfo) {
                    telemetry.addLine("Tuning info:");
                    telemetry.addData("Motor running? [x]", runMotor);
                    telemetry.addData("Motor reversed? [a]", motorReversed);
                    telemetry.addData("Current speed [U/D]", current_speed);
                    telemetry.addData("Current tuning [L/R]", "{+/-} 1/" + tuningDivisor + ", ({+/-} " + tuningDivisor + ")");


                    telemetry.addLine("\nWheels:");
                    telemetry.addData("WheelMotor Power", WeeeMotor.getPower());
                    telemetry.addData("Velocity", WeeeMotor.getVelocity());
                    telemetry.addData("Velocity Deg", WeeeMotor.getVelocity(AngleUnit.DEGREES));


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
                    telemetry.addData("WheelMotor", WeeeMotor.getPortNumber());
                    //telemetry.addData("Color", Functions.GetColor(this, hardwareMap, telemetry, testMode));
                }

            }
        }
    }
}