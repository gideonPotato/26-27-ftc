package org.firstinspires.ftc.teamcode.V2.systems.utils;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.V1.robot.RobotConstants;
import org.firstinspires.ftc.teamcode.V2.systems.utils.RobotConstants.Alliance;
import org.firstinspires.ftc.teamcode.V2.systems.Drivetrain;

public final class GoalTracker {
    Drivetrain drivetrain;
    Alliance alliance;
    Pose goal;

    public GoalTracker(Drivetrain drivetrain, Alliance alliance) {
        this.drivetrain = drivetrain;
        this.alliance = alliance;
    }

    public Pose getRobotPose(){return drivetrain.getRobotPose();}
    // public so we can get both the current pose and the target pose from the same object

    public Pose getGoalPose(){
        return goal;
    }

    public Pose RobotPoseToTurretPose(Pose robotPose){
        double x = robotPose.x();
        double y = robotPose.y();
        double angle = robotPose.heading();
        y = y + Math.cos(angle);
        x = x + Math.sin(angle);
        return new Pose(x, y);
    }

    public Command update = Commands.infinite(() -> {
        if (getRobotPose().y() < 72) {
            if (alliance == Alliance.BLUE) goal = RobotConstants.Poses.blueAudience; else goal = RobotConstants.Poses.redAudience;
        } else if (alliance == Alliance.BLUE) goal = RobotConstants.Poses.blueScoring; else goal = RobotConstants.Poses.redScoring;
    });
}
