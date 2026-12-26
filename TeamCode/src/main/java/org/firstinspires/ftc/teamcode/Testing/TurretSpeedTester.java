package org.firstinspires.ftc.teamcode.Testing;

import static org.firstinspires.ftc.teamcode.TurretConstants.flywheelRpmToTicksPerSecond;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoController;

import org.firstinspires.ftc.teamcode.FlywheelController;
import org.firstinspires.ftc.teamcode.Functions;
import org.firstinspires.ftc.teamcode.TurretConstants;

@TeleOp(name = "Turret Speed Tester", group = "Testing")
public class TurretSpeedTester extends LinearOpMode {

    private DcMotor WeeeMotor;

    @Override
    public void runOpMode() {
        boolean testMode;

        DcMotorEx Launcher = hardwareMap.get(DcMotorEx.class, "Launcher");

        Launcher.setDirection(DcMotorSimple.Direction.REVERSE);

        FlywheelController flywheelController = new FlywheelController(Launcher, hardwareMap);

        boolean previousGamepad2Y = false;

        int speedMode = 1;
        double currentSpeed = 0; //rpm
        double rpm = 0;

        int ModeMin = 0;
        int ModeMax = 6;

        float verticalGp1_left;
        float horizontalGp1_left;
        float verticalGp1_right;
        float horizontalGp1_right;

        boolean debugInfo = true;


        waitForStart();
        if (opModeIsActive()) {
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


                if(gamepad1.rightBumperWasPressed()) {
                    speedMode = Functions.clampInt(speedMode+1, ModeMax, ModeMin);
                }
                if(gamepad1.leftBumperWasPressed()) {
                    speedMode = Functions.clampInt(speedMode-1, ModeMax, ModeMin);
                }

                rpm = modeGet(speedMode);

                currentSpeed = flywheelRpmToTicksPerSecond(rpm);

                TurretConstants.FLYWHEEL_TARGET_TICKS_PER_SECOND = currentSpeed;

                if (gamepad1.y && !previousGamepad2Y) {
                    flywheelController.toggle();
                }
                previousGamepad2Y = gamepad1.y;

                flywheelController.update();


                if (debugInfo) {
                    telemetry.addLine("Tester Info:");
                    telemetry.addData("Mode", speedMode);
                    telemetry.addData("Speed in RPM", rpm);
                    telemetry.addData("Flywheel Enabled", flywheelController.isEnabled());
                    telemetry.addData("Flywheel Velocity", "%.1f", flywheelController.getCurrentVelocity());
                    telemetry.addData("Flywheel Target", "%.1f", flywheelController.getTargetVelocity());
                    telemetry.addData("Launcher power", Launcher.getPower());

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
                    telemetry.addData("Launcher", Launcher.getPortNumber());
                }
            }
        }
        flywheelController.stop();
    }
    public int modeGet(int n){
        switch (n) {
            case 0:
                return 0;
            case 1:
                return 2000;
            case 2:
                return 2500;
            case 3:
                return 3000;
            case 4:
                return 3500;
            case 5:
                return 4000;
            case 6:
                return 4500;
        }
        return 0;
    }
}