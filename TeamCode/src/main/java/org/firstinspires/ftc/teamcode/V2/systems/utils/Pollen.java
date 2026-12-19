package org.firstinspires.ftc.teamcode.V2.systems.utils;

import com.pedropathing.math.Pose;
import com.qualcomm.hardware.limelightvision.LLResultTypes;

import org.firstinspires.ftc.teamcode.V2.systems.motors.Drivetrain;
import org.firstinspires.ftc.teamcode.V2.systems.utils.RobotConstants.*;

public class Pollen {
    private static Drivetrain drivetrain;
    private Pose position;

    public Pollen(LLResultTypes.DetectorResult detection){

    }

    public static void setDrivetrain(Drivetrain drivetrain){
        Pollen.drivetrain = drivetrain;
        // should define a single drivetrain object for all of the pollen instances
    }

    private Pose getPosition(LLResultTypes.DetectorResult detection){
        double elevation = SubsystemConstants.pollenRadius - SubsystemConstants.cameraHeight;
        double bearing = detection.getTargetXDegrees(); // look up what the NoCrosshair version of getTargetXDegrees does, might be better
        double range = elevation / Math.tan(SubsystemConstants.cameraAngle + detection.getTargetYDegrees());
        Pose offsetPose = new Pose();
    }

}
