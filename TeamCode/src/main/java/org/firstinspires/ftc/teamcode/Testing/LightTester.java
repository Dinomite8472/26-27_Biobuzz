package org.firstinspires.ftc.teamcode.Testing;

import static org.firstinspires.ftc.teamcode.Functions.lightColorToPosition;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Light;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name = "Light & rumble Tester", group = "Testing")
public class LightTester extends OpMode {

    Servo Light1;

    double value = 0;
    int stage = 0;

    @Override
    public void init() {
        Light1 = hardwareMap.get(Servo.class, "Light1");
    }

    @Override
    public void loop(){
        /*value += 0.003;
        if(value > 0.722) {
            value = 0.277;
        }

         */

        if(gamepad1.dpadUpWasPressed()) {
            stage++;
        }

        if(gamepad1.dpadDownWasPressed()) {
            stage--;
        }

        if(gamepad1.xWasPressed()) {
            gamepad1.rumble(2000);
        }

        if(gamepad1.yWasPressed()) {
            gamepad1.rumble(0.2, 0.7, 5000);
        }

        value = lightColorToPosition(stage);

        Light1.setPosition(value);

        telemetry.addData("Current value", value);
        telemetry.addData("Current color", stage);
        telemetry.update();
    }
}
