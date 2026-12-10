package org.firstinspires.ftc.teamcode.V2.systems.utils;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.V1.robot.RobotConstants;
import org.firstinspires.ftc.teamcode.V2.systems.utils.RobotConstants.Alliance;
import org.firstinspires.ftc.teamcode.V2.systems.Drivetrain;

public class GoalTracker {
    Drivetrain drivetrain;
    Alliance alliance;
    Pose goal;

    public GoalTracker(Drivetrain drivetrain, Alliance alliance) {
        this.drivetrain = drivetrain;
        this.alliance = alliance;
    }

    private Pose getRobotPose(){
        return drivetrain.getRobotPose();
    }

    public Pose getGoalPose(){
        return goal;
    }

    public Command update = Commands.infinite(() -> {
        if (getRobotPose().y() < 72) {
            if (alliance == Alliance.BLUE) goal = RobotConstants.Poses.blueAudience; else goal = RobotConstants.Poses.redAudience;
        } else if (alliance == Alliance.BLUE) goal = RobotConstants.Poses.blueScoring; else goal = RobotConstants.Poses.redScoring;
    });
}
