package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class FlywheelController {

    private final DcMotorEx motor;
    private final VoltageSensor voltageSensor;

    private boolean enabled = false;

    private double targetVelocity = 0.0;

    private double currentVoltage = 0;
    private double minimumVoltage = Double.POSITIVE_INFINITY;

    public FlywheelController(
            DcMotorEx motor,
            HardwareMap hardwareMap
    ) {
        this.motor = motor;

        if (hardwareMap.voltageSensor.iterator().hasNext()) {
            voltageSensor = hardwareMap.voltageSensor.iterator().next();
        } else {
            voltageSensor = null;
        }

        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motor.setPower(0);
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;

        if (!enabled) {
            motor.setVelocity(0);
            motor.setPower(0);
        }
    }

    public void update() {

        updateVoltage();

        if (!enabled || targetVelocity <= 0) {
            motor.setVelocity(0);
            return;
        }

        motor.setVelocity(targetVelocity);
    }

    private void updateVoltage() {

        if (voltageSensor == null) {
            currentVoltage = 0;
            return;
        }

        currentVoltage = voltageSensor.getVoltage();

        if (currentVoltage > 0) {
            minimumVoltage = Math.min(
                    minimumVoltage,
                    currentVoltage
            );
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public double getCurrentVelocity() {
        return motor.getVelocity();
    }

    public double getTargetVelocity() {
        return targetVelocity;
    }

    public boolean isAtSpeed() {
        return enabled
                && getTargetVelocity() > 0
                && Math.abs(
                getCurrentVelocity() - getTargetVelocity()
        ) <= TurretConstants.FLYWHEEL_TOLERANCE_TPS;
    }

    public double getCurrentVoltage() {
        return currentVoltage;
    }

    public double getMinimumVoltage() {
        return minimumVoltage == Double.POSITIVE_INFINITY
                ? 0 : minimumVoltage;
    }

    public boolean isLowVoltage() {
        return currentVoltage > 0
                && currentVoltage
                < TurretConstants.LOW_BATTERY_WARNING_VOLTS;
    }

    public void stop() {
        enabled = false;
        motor.setVelocity(0);
        motor.setPower(0);
    }

    public void setTargetVelocity(double ticksPerSecond) {
        targetVelocity = Math.max(0.0, ticksPerSecond);
    }
}