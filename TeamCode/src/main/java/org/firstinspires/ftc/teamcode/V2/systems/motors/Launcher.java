package org.firstinspires.ftc.teamcode.V2.systems.motors;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.V2.systems.utils.BallCount;
import org.firstinspires.ftc.teamcode.V2.systems.utils.GoalTracker;
import org.firstinspires.ftc.teamcode.V2.systems.utils.PIDController;
import org.firstinspires.ftc.teamcode.V2.systems.utils.RobotConstants.*;

public class Launcher {
    public final DcMotorEx motor;
    // make this private once you have it tuned
    private final GoalTracker goalTracker;
    private final PIDController controller;
    private final Servo leftServo, rightServo;

    private double hoodPosition;
    private double wheelVelocity;

    private double previousVelocity = 0;
    private boolean dipAlreadyCounted = false;


    public Launcher(HardwareMap hardwareMap, GoalTracker goalTracker){
        motor = hardwareMap.get(DcMotorEx.class, DeviceNames.flywheelMotor);
        leftServo = hardwareMap.get(Servo.class, DeviceNames.leftHoodServo);
        rightServo = hardwareMap.get(Servo.class, DeviceNames.rightHoodServo);
        controller = new PIDController(SubsystemConstants.flywheelKP ,SubsystemConstants.flywheelKI ,SubsystemConstants.flywheelKD ,SubsystemConstants.flywheelKF, hardwareMap);
        this.goalTracker = goalTracker;
    }

    private void reloadPIDValues(){
        controller.updateConstants(SubsystemConstants.flywheelKP, SubsystemConstants.flywheelKI, SubsystemConstants.flywheelKD, SubsystemConstants.flywheelKF);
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

    private void getFlywheelSpeedAndAngleAndAlsoRunThingsThisNameIsFarTooLong(){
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
        } else if (hoodPosition < SubsystemConstants.minHoodServoPosition) {
            // same as above
        }
        actuateMotors();
        countBallExits();
    }

    private void actuateMotors(){
        double wheelSpeedError = wheelVelocity - motor.getVelocity();
        double wheelPower = controller.returnPower(wheelSpeedError);
        motor.setPower(wheelPower);
        leftServo.setPosition(hoodPosition);
        rightServo.setPosition(1 - hoodPosition);
    }

    private void countBallExits(){
        boolean meetsThreshold = motor.getVelocity() < previousVelocity && motor.getVelocity() < wheelVelocity - SubsystemConstants.flywheelSpeedDipTolerance;

        if (meetsThreshold && !dipAlreadyCounted) {
            BallCount.balls--;
        }
        dipAlreadyCounted = meetsThreshold;

        previousVelocity = motor.getVelocity();
    }

    // TODO: flywheel rpm needs to be used to count balls as they exit

    public Command runLauncher = Commands.infinite(this::getFlywheelSpeedAndAngleAndAlsoRunThingsThisNameIsFarTooLong);

    public Command reloadPidValues = Commands.instant(this::reloadPIDValues);
}
