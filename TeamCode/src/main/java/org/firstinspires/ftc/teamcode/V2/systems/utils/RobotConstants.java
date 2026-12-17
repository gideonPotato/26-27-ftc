package org.firstinspires.ftc.teamcode.V2.systems.utils;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;

import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

public class RobotConstants {
    public static class DeviceNames {
        // Motors
        public static String intakeMotor = "intake";
        public static String transferMotor = "transfer";
        public static String turretMotor = "turret";
        public static String flywheelMotor = "flywheel";

        // Servos
        public static String leftHoodServo = "leftHood";
        public static String rightHoodServo = "rightHood";

        // Sensors
        public static String transferBeamBreak = "intakeBreak";
        public static String leftTurretLimitSwitch = "leftLimit";
        public static String rightTurretLimitSwitch = "rightLimit";
        public static String limelight = "limelight";
    }

    @Configurable
    public static class SubsystemConstants {
        // motor powers/pid constants
        public static double intakeIn = 1;
        public static double intakeOut = -1;
        public static double intakeHold = 0;
        public static double intakeIdle = -0/*.25*/;

        public static double transferIn = 1;
        public static double transferHold = 0;
        public static double transferOut = -.25;

        public static double turretHomePower = 0.02;
        public static double turretKP = 0.0015;
        public static double turretKI = 0;
        public static double turretKD = 0.00004;
        public static double turretKF = 0; // keep this 0, we don't want a constant power being applied

        public static double flywheelSpeedDipTolerance = 100;
        public static double flywheelKP = 0.001;
        public static double flywheelKI = 0;
        public static double flywheelKD = 0;
        public static double flywheelKF = 0.0051;

        public static double maxHoodServoPosition = .75;
        public static double minHoodServoPosition = .25;

        // sensors
        public static double beamBreakDistance = 5; // this should be a value between what the distance sensor reads with no ball, and what it reads with a ball, in millimeters

        public static int maxBalls = 4;

        // limelight
        public static int ballTrackingPipeline = 0;
        public static double pollenRadius = 1.4;
        public static double cameraHeight = 0;
        public static double cameraAngle = 0; // how far down the camera is pitched (should be a negative amount of radians)

        // for panels
        public static double robotWidth = 13.5; // get actual values for these later
        public static double robotLength = 16.5; // not including intake bar
        public static double frontOffset = 3; // intake bar distance past regular chassis
        public static double centerCornerDistance = Math.sqrt(Math.pow(robotWidth, 2) + Math.pow(robotLength, 2)) / 2; // if this gets used, it'll be for drawing robot rectangle
    }

    public static class Conversions {
        private static final double encoderTicksPerTurretDegree = -2.96;
        private static final double encoderTicksPerTurretRadian = Math.toDegrees(encoderTicksPerTurretDegree);
        private static final double servoRangesPerHoodRadian = 0; // i lost the value and don't feel like recalculating it :p      also see hoodServoOffset
        private static final double encoderTicksPerFlywheelInch = 3.14606; // this isn't pi, but it's oddly close
        private static final double hoodServoOffset = 0; // i think this is needed, because 0 on the servos is not straight up

        public static int radiansToTurretTicks(double angle){
            return (int) Math.round(angle * encoderTicksPerTurretRadian);
        }
        public static double turretTicksToRadians(double ticks){
            return ticks / encoderTicksPerTurretRadian;
        }
        public static int inchesToFlywheelTicks(double distance) {
            return (int) Math.round(distance * encoderTicksPerFlywheelInch);
        }
        public static double hoodRadiansToServoPos(double angle) {
            return angle * servoRangesPerHoodRadian + hoodServoOffset;
        }
    }

    @Configurable
    public static class TrajectoryParams {
        // all physics calculations are in inches, seconds, and radians because that's what requires the least conversion
        private static final double finalSlopeDegrees = -55;
        private static final double finalSlopeRadians = Math.toRadians(finalSlopeDegrees);
        public static double finalSlope = Math.tan(finalSlopeRadians);

        public static double turretHeight = 10;
        public static double targetHeight = 59; // this is what i had on desmos, i don't really trust it
        public static double turretForwardsOffset = -3.25; // distance the turret is forward from the center of rotation of the robot
        public static double turretLateralOffset = 0; // same, but sideways (we shouldn't need to set this to something other than zero unless we move the turret)

        public static double gravity = 385.8268; // in inches/sec^2

    }

    public static class Poses {
        public static Pose redAudience = new Pose(60, 50);
        public static Pose redScoring = new Pose(60, 94);
        public static Pose blueAudience = new Pose(89, 50);
        public static Pose blueScoring = new Pose(89, 94);

        public static Pose startPose = new Pose(6.8, 8.9, Math.toRadians(90));

        public static List<Pose> resetPoses = List.of(startPose); // add more poses to reset to, probably just corners for now
    }

    public enum Alliance {
        RED,
        BLUE
    }


}
