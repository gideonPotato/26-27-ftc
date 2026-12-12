package org.firstinspires.ftc.teamcode.V2.systems.motors;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.V2.systems.utils.GoalTracker;
import org.firstinspires.ftc.teamcode.V2.systems.utils.PIDController;
import org.firstinspires.ftc.teamcode.V2.systems.utils.RobotConstants.*;

import java.util.List;

public class Flywheel {
    private final DcMotorEx motor;
    private final GoalTracker goalTracker;
    private final PIDController controller;

    private double hoodPosition;
    private double wheelVelocity;

    public Flywheel(HardwareMap hardwareMap, GoalTracker goalTracker){
        motor = hardwareMap.get(DcMotorEx.class, DeviceNames.flywheelMotor);
        List<VoltageSensor> voltageSensors = hardwareMap.getAll(VoltageSensor.class);
        if (voltageSensors.size() != 1) {
            telemetry.addData("actually, you were mistaken. there's not one voltage sensor, there are", voltageSensors.size());
            telemetry.update();
        }
        VoltageSensor voltageSensor = voltageSensors.get(0);
        controller = new PIDController(SubsystemConstants.flywheelKP ,SubsystemConstants.flywheelKI ,SubsystemConstants.flywheelKD ,SubsystemConstants.flywheelKF, voltageSensor);
        this.goalTracker = goalTracker;
    }

    // evil and intimidating calculations
    private double horizontalDistance(){
        Pose robotPose = goalTracker.getRobotPose();
        Pose turretPose = goalTracker.RobotPoseToTurretPose(robotPose);
        Pose goalPose = goalTracker.getGoalPose();
        double x = goalPose.x() - turretPose.x();
        double y = goalPose.y() - turretPose.y();
        return Math.sqrt(
                Math.pow(x, 2) +
                Math.pow(y, 2)
        );
    }

    private double verticalDistance(){
        return TrajectoryParams.targetHeight - TrajectoryParams.turretHeight;
    }

    private double scoringSlope(){
        return TrajectoryParams.finalSlope;
    }

    private void getFlywheelSpeedAndAngle(){
        double x = horizontalDistance();
        double y = verticalDistance();
        double m = scoringSlope();
        double a = (m*x - y) / Math.pow(x, 2);
        double b = m - 2*a*x;
        double hoodRadians = Math.atan(b);
        hoodPosition = Conversions.hoodRadiansToServoPos(hoodRadians);
        double vertexX = -b / 2*a;
        double vertexY = a*Math.pow(vertexX, 2) + b*vertexX;
        double verticalVelocity = Math.sqrt(2 * TrajectoryParams.gravity * vertexY);
        double totalVelocity = verticalVelocity / Math.sin(hoodRadians);
        wheelVelocity = Conversions.inchesToFlywheelTicks(totalVelocity);
        if (hoodPosition > SubsystemConstants.maxHoodServoPosition) {
            // add logic to adjust TrajecoryParams.finalSlope accordingly here
            telemetry.addLine("hood can't go that far, is more than " + SubsystemConstants.maxHoodServoPosition);
        } else if (hoodPosition < SubsystemConstants.minHoodServoPosition) {
            // same as above
            telemetry.addLine("hood can't go that far, is less than " + SubsystemConstants.minHoodServoPosition);
        }
        telemetry.update();
    }
}
