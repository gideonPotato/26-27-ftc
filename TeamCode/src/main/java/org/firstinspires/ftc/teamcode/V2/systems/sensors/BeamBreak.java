package org.firstinspires.ftc.teamcode.V2.systems.sensors;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;
import com.qualcomm.hardware.rev.Rev2mDistanceSensor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.V2.systems.utils.BallCount;
import org.firstinspires.ftc.teamcode.V2.systems.utils.RobotConstants.*;

public class BeamBreak {
    Rev2mDistanceSensor sensor;
    private boolean triggerLatch = false;

    public BeamBreak(HardwareMap hardwareMap) {
        sensor = hardwareMap.get(Rev2mDistanceSensor.class, DeviceNames.transferBeamBreak);
    }

    private void incrementBallCount(){
        BallCount.balls ++;
    }

    private void countBalls() {
        if (sensor.getDistance(DistanceUnit.CM) < SubsystemConstants.beamBreakDistance) {
            if (!triggerLatch) {
                incrementBallCount();
            }
            triggerLatch = true;
        } else {
            triggerLatch = false;
        }
    }

    public Command updateBallCount = Commands.infinite(this::countBalls);
}
