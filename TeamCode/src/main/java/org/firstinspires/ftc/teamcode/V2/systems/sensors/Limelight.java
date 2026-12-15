package org.firstinspires.ftc.teamcode.V2.systems.sensors;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.V2.systems.utils.RobotConstants.*;

import java.util.List;

public class Limelight {
    Limelight3A camera;
    LLResult result;
    List<LLResultTypes.DetectorResult> pollenList;


    public Limelight(HardwareMap hardwareMap){
        camera = hardwareMap.get(Limelight3A.class, DeviceNames.limelight);
        camera.pipelineSwitch(SubsystemConstants.ballTrackingPipeline);
        camera.start();
    }


    private void refresh(){
        result = camera.getLatestResult();
        pollenList = result.getDetectorResults();

    }

    private void processPollenDetections(List<LLResultTypes.DetectorResult> detections){

        for (LLResultTypes.DetectorResult pollen : detections) {

        }
    }
}
