package org.firstinspires.ftc.teamcode.V2.systems.motors;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.V2.systems.utils.GoalTracker;
import org.firstinspires.ftc.teamcode.V2.systems.utils.PIDController;
import org.firstinspires.ftc.teamcode.V2.systems.utils.RobotConstants.*;

import java.util.List;

public class Turret {
    private final DcMotorEx motor;
    private final GoalTracker goalTracker;
    private final PIDController controller;

    public Turret(HardwareMap hardwareMap, GoalTracker goalTracker) {
        this.goalTracker = goalTracker;
        motor = hardwareMap.get(DcMotorEx.class, DeviceNames.turretMotor);
        // todo: home/reset encoder here
        List<VoltageSensor> voltageSensors = hardwareMap.getAll(VoltageSensor.class);
        if (voltageSensors.size() != 1) {
            telemetry.addData("actually, you were mistaken. there's not one voltage sensor, there are", voltageSensors.size());
            telemetry.update();
        }
        VoltageSensor voltageSensor = voltageSensors.get(0);
        controller = new PIDController(SubsystemConstants.turretKP, SubsystemConstants.turretKI, SubsystemConstants.turretKD, SubsystemConstants.turretKF, voltageSensor);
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
        return Math.atan2(xOffset, yOffset);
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

    }

    public Command runTurret = Commands.infinite(this::moveTurret);

    public Command reloadPIDValues = Commands.instant(this::reloadPIDValues);
}
