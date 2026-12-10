package org.firstinspires.ftc.teamcode.V2.systems.utils;

public class PIDController {
    private double kP, kI, kD, kF;
    private double integralSum = 0;
    private double previousError = 0;

    public PIDController(double kP, double kI, double kD, double kF){
        this.kP = kP;
        this.kI = kI;
        this.kD = kD;
        this.kF = kF;
    }

    public void updateConstants(double p, double i, double d, double f){
        kP = p;
        kI = i;
        kD = d;
        kF = f;
    }

    public double returnValue(double deltaTime, double error) {
        double sum = kP * error;
        integralSum += error * deltaTime;
        sum += kI * integralSum;
        double errorDerivative = (error - previousError)/ deltaTime;
        sum += kD * errorDerivative;
        sum += kF;
        previousError = error;
        return sum;
    }
}
