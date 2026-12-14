package org.firstinspires.ftc.teamcode.V2.systems.motors;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.V2.systems.utils.GoalTracker;
import org.firstinspires.ftc.teamcode.V2.systems.utils.PIDController;
import org.firstinspires.ftc.teamcode.V2.systems.utils.RobotConstants.*;

public class Turret {
    private final DcMotorEx motor;
    private final GoalTracker goalTracker;
    private final PIDController controller;

    public Turret(HardwareMap hardwareMap, GoalTracker goalTracker) {
        this.goalTracker = goalTracker;
        motor = hardwareMap.get(DcMotorEx.class, DeviceNames.turretMotor);
        // todo: home/reset encoder here
        controller = new PIDController(SubsystemConstants.turretKP, SubsystemConstants.turretKI, SubsystemConstants.turretKD, SubsystemConstants.turretKF, hardwareMap);
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    // exists for tuning
    private void reloadPIDValues(){
        controller.updateConstants(SubsystemConstants.turretKP, SubsystemConstants.turretKI, SubsystemConstants.turretKD, SubsystemConstants.turretKF);
    }

    private double getAbsoluteRadiansToTarget() {
        Pose robotPose = goalTracker.getRobotPose();
        Pose turretPose = goalTracker.RobotPoseToTurretPose(robotPose);
        Pose targetPose = goalTracker.getGoalPose();
        double xOffset = targetPose.x() - turretPose.x();
        double yOffset = targetPose.y() - turretPose.y();
        return Math.atan2(yOffset, xOffset);
    }

    private double getRelativeRadiansFromAbsolute(double angle){
        double robotHeading = goalTracker.getRobotPose().heading();
        return angle - robotHeading;
    }

    private void moveTurret(){
        double targetAngle = getAbsoluteRadiansToTarget();
        targetAngle = getRelativeRadiansFromAbsolute(targetAngle);
        int ticks = Conversions.radiansToTurretTicks(targetAngle);
        // IMPORTANT: 0 ticks is to the right of the robot, not forwards as it has been in the past
        int currentPos = motor.getCurrentPosition();
        int error = ticks - currentPos;
        double power = controller.returnPower(error);
        motor.setPower(power);
    }

    public double getTurretHeading() {
        double ticks = motor.getCurrentPosition();
        return Conversions.turretTicksToRadians(ticks);
    }

    public Command runTurret = Commands.infinite(this::moveTurret);

    public Command reloadPIDValues = Commands.instant(this::reloadPIDValues);
}
