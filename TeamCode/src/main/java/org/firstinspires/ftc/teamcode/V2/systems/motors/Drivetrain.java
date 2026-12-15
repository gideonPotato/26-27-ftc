package org.firstinspires.ftc.teamcode.V2.systems.motors;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.V2.systems.utils.RobotConstants;

public class Drivetrain {
    private Follower follower;

    public Drivetrain(Follower follower){
        this.follower = follower;
        follower.setPose(RobotConstants.Poses.startPose);
        follower.update();
    }

    public void drive(double forward, double lateral, double spin) {
        DrivePowers powers = ManualDrive.fieldCentric(-forward, -lateral, -spin, follower.pose().heading());
        follower.manual(powers);
    }

    public Command resetPose = Commands.instant(() -> {
        double lowestError = 999999; // set this really high so that we guaranteed get a better pose
        Pose currentPose = getRobotPose();
        Pose bestMatch = currentPose;
        for (Pose pose: RobotConstants.Poses.resetPoses) {
            double x = currentPose.x() - pose.x();
            double y = currentPose.y() - pose.y();
            double error = Math.sqrt(Math.pow(x, 2) + Math.pow(y, 2)); // maybe update this to consider heading?
            if (error < lowestError) {
                bestMatch = pose;
            }
        }
        follower.setPose(bestMatch);
        follower.update();
    });

    public Command updateFollower = Commands.infinite(() -> follower.update());

    public Pose getRobotPose() {
        return follower.pose();
    }
}
