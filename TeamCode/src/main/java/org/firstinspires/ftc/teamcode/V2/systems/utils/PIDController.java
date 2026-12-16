package org.firstinspires.ftc.teamcode.V2.systems.utils;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import java.util.List;

public class PIDController {
    private double kP, kI, kD, kF;
    private double integralSum = 0;
    private double previousError = 0;
    private double lastTime = 0;
    private final ElapsedTime time = new ElapsedTime();
    private final VoltageSensor voltageSensor;

    public PIDController(double kP, double kI, double kD, double kF, HardwareMap hardwareMap){
        updateConstants(kP, kI, kD, kF);
        List<VoltageSensor> voltageSensors = hardwareMap.getAll(VoltageSensor.class);
        this.voltageSensor = voltageSensors.get(0);
    }

    public void updateConstants(double p, double i, double d, double f){
        kP = p;
        kI = i;
        kD = d;
        kF = f;
        time.reset();
    }

    public double returnPower(double error) {
        double currentTime = time.time();
        double deltaTime = currentTime - lastTime;
        double sum = kP * error;
        integralSum += error * deltaTime;
        sum += kI * integralSum;
        double errorDerivative = (error - previousError)/ deltaTime;
        sum += kD * errorDerivative;
        sum += kF;
        sum *= voltageSensor.getVoltage();
        previousError = error;
        lastTime = currentTime;
        return sum;
    }
}
