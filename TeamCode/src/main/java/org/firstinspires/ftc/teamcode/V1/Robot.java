package org.firstinspires.ftc.teamcode.V1.robot;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.ivy.groups.Groups;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.V1.robot.systems.BallCountClass;
import org.firstinspires.ftc.teamcode.V1.robot.systems.Drivetrain;
import org.firstinspires.ftc.teamcode.V1.robot.systems.Flywheel;
import org.firstinspires.ftc.teamcode.V1.robot.systems.GoalTracker;
import org.firstinspires.ftc.teamcode.V1.robot.systems.InputHandler;
import org.firstinspires.ftc.teamcode.V1.robot.systems.Intake;
import org.firstinspires.ftc.teamcode.V1.robot.systems.LynxHandler;
import org.firstinspires.ftc.teamcode.V1.robot.systems.Transfer;
import org.firstinspires.ftc.teamcode.V1.robot.systems.Turret;
import org.firstinspires.ftc.teamcode.V1.robot.RobotConstants.*;

public class Robot {

    private final Drivetrain drivetrain;
    private final Intake intake;
    private final Transfer transfer;
    private final Turret turret;
    private final Flywheel flywheel;
    private final LynxHandler lynxHandler;
    private final BallCountClass ballCounter;
    private final GoalTracker goalTracker;
    private final Follower follower;
    private final InputHandler inputs;
    public Command updateTelemetry;

    public Robot(HardwareMap hardwareMap, Alliance alliance, Gamepad gamepad1, Gamepad gamepad2, Telemetry telemetry) {
        this.ballCounter = new BallCountClass();
        this.drivetrain = new Drivetrain(hardwareMap);
        this.follower = drivetrain.follower;
        this.goalTracker = new GoalTracker(follower, alliance);
        this.lynxHandler = new LynxHandler(hardwareMap);

        this.inputs = new InputHandler(gamepad1, gamepad2);

        this.intake = new Intake(hardwareMap, ballCounter);
        this.transfer = new Transfer(hardwareMap,ballCounter);
        this.turret = new Turret(hardwareMap, goalTracker, follower, ballCounter, telemetry);
        this.flywheel = new Flywheel(hardwareMap, ballCounter, follower, goalTracker, telemetry);

        // TEMPORARY
        follower.setPose(new Pose(1,1,0));
        follower.update();
        updateTelemetry = Commands.instant(telemetry::update);
    }



    public Command teleopInstants() {
        return Groups.loop(
                Groups.parallel(
                    drivetrain.update,
                    transfer.countBalls(),
                    flywheel.countBalls(),

                    goalTracker.updateGoal,
                    lynxHandler.update,

                    drivetrain.driveWithPowers(inputs.driveForward(), inputs.driveLateral(), inputs.driveAngular()),
//                    intake.runIntake,
//                    transfer.runTransfer,
                    turret.runTurret
//                    flywheel.runTurret
                )
        );
    }

    public Command teleopRun() {
        return teleopInstants();
    }

    public Command homeTurret() {
        return turret.home;
    }
}
