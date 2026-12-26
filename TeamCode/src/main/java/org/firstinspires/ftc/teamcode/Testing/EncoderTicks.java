package org.firstinspires.ftc.teamcode.Testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "EncoderTicks", group = "Testing")
public class EncoderTicks extends OpMode {

    private DcMotorEx motor;

    public void init()
    {
        motor = hardwareMap.get(DcMotorEx.class, "Launcher");
        motor.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
    }


    @Override
    public void loop() {
        telemetry.addData("Encoder Ticks", motor.getCurrentPosition());
        telemetry.update();
    }

}
