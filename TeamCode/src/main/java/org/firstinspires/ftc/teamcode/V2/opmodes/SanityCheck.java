package org.firstinspires.ftc.teamcode.V2.opmodes;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.V2.systems.motors.*;
import org.firstinspires.ftc.teamcode.V2.systems.utils.*;
import org.firstinspires.ftc.teamcode.V2.systems.motors.Drivetrain;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp
public class SanityCheck extends LinearOpMode {

    Follower follower;
    Drivetrain drivetrain;

    GoalTracker goalTracker;

    Intake intake;
    Transfer transfer;
    Turret turret;
    Launcher launcher;
    PanelsThing panelsThing;

    @Override
    public void runOpMode(){

        follower = Constants.create(hardwareMap);

        drivetrain = new Drivetrain(follower);

        goalTracker = new GoalTracker(drivetrain, RobotConstants.Alliance.RED);

        intake = new Intake(hardwareMap);
        transfer = new Transfer(hardwareMap);
        turret = new Turret(hardwareMap, goalTracker);
        launcher = new Launcher(hardwareMap, goalTracker);

        panelsThing = new PanelsThing(goalTracker, turret);

        Scheduler.reset();
        BallCount.reset();

        waitForStart();
        if (isStopRequested()) return;

        Scheduler.schedule(intake.updateIntake);
        Scheduler.schedule(transfer.updateTransfer);
        Scheduler.schedule(drivetrain.updateFollower);
        Scheduler.schedule(goalTracker.update);
        Scheduler.schedule(turret.runTurret);
        Scheduler.schedule(launcher.runLauncher);
        Scheduler.schedule(panelsThing.updatePanels());

        while (opModeIsActive()){
            Scheduler.execute();
            manageInputs();
            manageTelemetry();
            telemetry.update();
        }
        Scheduler.reset();
    }

    private void manageInputs(){
        if (gamepad1.dpadUpWasPressed()) BallCount.balls++;
        if (gamepad1.dpadDownWasPressed()) BallCount.balls--;
        transfer.shouldLaunch = gamepad1.left_trigger_pressed;

        drivetrain.drive(gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);

        if (gamepad1.share) {
            turret.reloadPIDValues.schedule();
            launcher.reloadPidValues.schedule();
            telemetry.addLine("resetting pid values");
        }
        if (gamepad1.options) {
            drivetrain.resetPose.schedule();
            telemetry.addLine("resetting robot Pose");
        }
    }

    private void manageTelemetry(){
        Pose robotPose = drivetrain.getRobotPose();

        telemetry.addData("ball count", BallCount.balls);
        telemetry.addData("drivetrain position", robotPose);
        telemetry.addData("turret position", goalTracker.RobotPoseToTurretPose(robotPose));
        telemetry.addData("goal we're pointing at", goalTracker.getGoalPose());
        telemetry.addData("flywheel speed", launcher.motor.getVelocity());
        telemetry.update();
    }
}
