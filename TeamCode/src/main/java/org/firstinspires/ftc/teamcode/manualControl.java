package org.firstinspires.ftc.teamcode;

import com.bylazar.configurables.annotations.Configurable;
import static com.pedropathing.api.Paths.line;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.ivy.pedro.PedroCommands;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.pedropathing.follower.Follower;


import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.V1.robot.RobotConstants.*;
import org.firstinspires.ftc.teamcode.V1.robot.RobotConstants;

@TeleOp
@Configurable
public class manualControl extends LinearOpMode {

    // variables(?)
    Pose robotPose;
    Pose goalPose;

    Follower follower;

    DcMotorEx intakeMotor;
    DcMotorEx transferMotor;
    DcMotorEx turretMotor;
    DcMotorEx flywheelMotor;

    Servo leftHood;
    Servo rightHood;

    Servo blockerServo;

    double hoodServoPos = 0.0;
    double flywheelVelocity = 1675;

    // pid variables
    // Tuning values
    public static double p = 0.2;
    public static double i = 0.0;
    public static double d = 0.1;

    // others
    double iv = 0;
    double pv = 0;
    double dv = 0;
    double ppv = 0;

    enum Alliance {
        red,
        blue
    }

    private final PoseFactory poseFactory = PoseFactory.radians();


    // constants
    double blockerClosed = 0.45;
    double blockerOpen = 0.70; //both of these set to smaller values to hopefully not break things

    double servoRangesPerHoodDegree = RobotConstants.Conversions.servoRangesPerHoodDegree; // currently set to 0 so it won't move until we get an actually correct value set
    double encoderTicksPerTurretDegree = RobotConstants.Conversions.encoderTicksPerTurretDegree; // this is negative because a positive encoder tick gives a negative turret degree
    double encoderTicksPerFlywheelCircumferenceInch = RobotConstants.Conversions.encoderTicksPerFlywheelInch;

    Alliance currentAlliance = Alliance.red;

    private final Pose redGoalAudience = poseFactory.of(60, 50, 0);
    private final Pose redGoalScoring = poseFactory.of(60, 94, 0);
    private final Pose blueGoalAudience = poseFactory.of(89, 50, 0);
    private final Pose blueGoalScoring = poseFactory.of(89, 94, 0);

    private final Pose startPose = Poses.startPose; // start the bot in this position (red tape corner, forward facing along red alliance area)

    private Command driveToShootingCommand;


    // binds
    boolean shouldIntake() { return gamepad1.right_trigger_pressed;}

    boolean shouldTransfer() { return gamepad1.left_trigger_pressed;}

    boolean shouldLaunch() { return gamepad1.left_trigger_pressed;}

    boolean reverseTransfer() { return gamepad1.a;}

    boolean driveToShootPos() { return gamepad1.b;}

    // functions
    private void moveHood(double angle) {
//        if (angle >= 5 && angle <= 20) { // check that this is within bounds (this is degrees forward from vertical)
            double servoPos = angle * servoRangesPerHoodDegree;
            leftHood.setPosition(servoPos);
            rightHood.setPosition(-servoPos);
//        }
    }

    private void moveTurret(double angle) {
        double target = angle * encoderTicksPerTurretDegree;
        double currentTicks = turretMotor.getCurrentPosition();
        double currentAngle = currentTicks / encoderTicksPerTurretDegree;
        double error = currentAngle - angle;
//        telemetry.addData("target angle", angle);
//        telemetry.addData("current ticks", currentTicks);
//        telemetry.addData("current relative turret angle", currentAngle);
//        telemetry.addData("current error", error);
        turretMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        turretMotor.setTargetPositionTolerance(1);
        turretMotor.setTargetPosition((int) target);
        turretMotor.setVelocity(9000); // makje it big
    }

    private Pose getCurrentTarget() { // copied from what was at the time redTeleop.java, which may or may not exist by the time you read this
        double y = robotPose.y();
        if (currentAlliance != Alliance.blue) {
            if (y > 72) {
                return redGoalScoring;
            } else {
                return redGoalAudience;
            }
        } else {
            if (y < 72) {
                return blueGoalScoring;
            } else {
                return blueGoalAudience;
            }
        }
    }

    private double getTurretHeading() {
        double x = goalPose.x() - robotPose.x();
        double y = goalPose.y() - robotPose.y();
        double absoluteHeading = Math.atan2(y, x);
        return Math.toDegrees(absoluteHeading - robotPose.heading());
    }

    private void setTrajectory() {
        double m = -55; // final slope              FOR FUTURE REFERENCE: I THINK THE REASON THIS DIDN'T WORK WELL WAS BECAUSE THIS VALUE IS AN ANGLE IN DEGREES WHEN IT SHOULD BE THE EQUIVALENT SLOPE
        double x = Math.sqrt(Math.pow(goalPose.x() - robotPose.x(), 2) + Math.pow(goalPose.y() - robotPose.y(), 2)); // direct horizontal distance from center of robot to goal (if this is inaccurate, that's probably because the turret isn't centered on the chassis)
        telemetry.addData("distance", x);
        telemetry.addData("target speed", flywheelVelocity);
        telemetry.addData("target angle", hoodServoPos);

        flywheelMotor.setVelocity(flywheelVelocity);
        leftHood.setPosition(1-hoodServoPos);
        rightHood.setPosition(hoodServoPos);
//
        if (gamepad1.dpadUpWasPressed()) flywheelVelocity += 25;
        if (gamepad1.dpadDownWasPressed()) flywheelVelocity -= 25;
        if (gamepad1.dpadLeftWasPressed()) hoodServoPos -= .1;
        if (gamepad1.dpadRightWasPressed()) hoodServoPos += .1;

//        double y = 60 - 12; // general estimate on the vertical distance from the center of the goal (60) to the turret (12). both are approximate, and in inches
//        double a = m * (x - y) / Math.pow(x, 2); // quadratic formula reference
//        double b = m - 2 * a * x; // this will be hell to debug if it's not functional. i am just copying this down from the desmos graph though, so we should be fine
//        double vertexX = -b / (2 * a); // me when determinant
//        double vertexY = a * Math.pow(vertexX, 2) + b * vertexX; // no constant term because our parabola lies on the origin (because our origin is the turret)
//        double g = 385.8268; // this is 9.8 m/s^2 in inches per second^2 because we're in inches for some reason
//        double exitVelocity = vertexY / vertexX - .5 * g * vertexX;
//        int flywheelVelocity = (int) (exitVelocity * encoderTicksPerFlywheelCircumferenceInch); // in/s * ticks/in = ticks/s which i think is what we want
//        double PIDValue = PIDLoop(flywheelVelocity, flywheelMotor.getVelocity());
//        double targetVelocity = PIDValue + Math.abs(flywheelVelocity) * .8;
//        flywheelMotor.setVelocity(targetVelocity);

        // ax^2+bx is our parabola, so 2ax+b should be its derivative
        // at the origin (also where we launch from) the derivative is 2a(0)+b -> b
        // so the angle should be arctan(b)
//        double hoodAngle = 90 - Math.atan(b);
//        moveHood(hoodAngle);
    }

    private void runTurret() {
        double relativeHeading = getTurretHeading();
        moveTurret(relativeHeading);
    }

    private void drive() {
        if (Scheduler.isScheduled(driveToShootingCommand)){
            if (!driveToShootPos()) {
                Scheduler.cancel(driveToShootingCommand);
            }
        } else if (driveToShootPos()) {
            driveToShootingCommand = runToPose(getShootingPose());
        } else {
            DrivePowers powers = ManualDrive.fieldCentric(
                    -gamepad1.left_stick_y,
                    -gamepad1.left_stick_x,
                    -gamepad1.right_stick_x,
                    follower.pose().heading()
            );
            ManualDrive.driveOrHold(follower, powers);
//            follower.manual(powers);
        }
        follower.update();
        robotPose = follower.pose();
        goalPose = getCurrentTarget();
    }

    private Pose getShootingPose() {
        double x = goalPose.x();
        double y = goalPose.y();
        y -= 72;
        y *= 3;
        y += 72;
        // take y, move it to 3 times the distance from the center
        return new Pose(x, y);
    }

    private Command runToPose(Pose target) {
        Pose current = robotPose;
        Path path = line(current, target);
        return PedroCommands.follow(follower, path);
    }

    private void randomStuff() {
        if (shouldIntake()) {
            intakeMotor.setPower(1);
        } else intakeMotor.setPower(0);

        if (shouldTransfer()) {
            transferMotor.setVelocity(1000);
        } else if (reverseTransfer()) {
            transferMotor.setPower(-.5);
        } else transferMotor.setPower(0);

        blockerServo.setPosition((shouldLaunch()) ? blockerOpen : blockerClosed); // (bool) ? thing1 : thing2 is equivalent to if (bool) { thing1 } else { thing2 }
    }

    private double PIDLoop(double targetVelocity, double realVelocity) {

        pv = targetVelocity - realVelocity;

        iv += pv;

        dv = pv - ppv;

        ppv = pv;

        return(p * pv  +  i * iv  +  d * dv);
    }


    @Override
    public void runOpMode() {

        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        follower.update();

        intakeMotor = hardwareMap.get(DcMotorEx.class, "intake");
        transferMotor = hardwareMap.get(DcMotorEx.class, "transfer");
        turretMotor = hardwareMap.get(DcMotorEx.class, "turret");
        flywheelMotor = hardwareMap.get(DcMotorEx.class, "flywheel");

        intakeMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        transferMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        turretMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        flywheelMotor.setDirection(DcMotorSimple.Direction.FORWARD);

        turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        turretMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        leftHood = hardwareMap.get(Servo.class, DeviceNames.leftHoodServo);
        rightHood = hardwareMap.get(Servo.class, DeviceNames.rightHoodServo);

        blockerServo = hardwareMap.get(Servo.class, "blocker");


        telemetry.update();

        waitForStart();
        if (isStopRequested()) return;

        while (opModeIsActive()) {

            drive();
            randomStuff();
            runTurret();
            setTrajectory();

//            telemetry.addData("x", robotPose.x());
//            telemetry.addData("y", robotPose.y());
//            telemetry.addData("heading", robotPose.heading());

            telemetry.update();
        }
    }
}
