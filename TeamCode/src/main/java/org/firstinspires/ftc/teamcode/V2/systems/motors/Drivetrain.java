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

    public Command updateFollower = Commands.infinite(() -> follower.update());

    public Pose getRobotPose() {
        return follower.pose();
    }
}
