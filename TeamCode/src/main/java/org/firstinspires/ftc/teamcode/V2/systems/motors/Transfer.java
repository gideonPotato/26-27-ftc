package org.firstinspires.ftc.teamcode.V2.systems.motors;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.V2.systems.utils.BallCount;
import org.firstinspires.ftc.teamcode.V2.systems.utils.RobotConstants.*;

public class Transfer {
    DcMotorEx motor;

    public Transfer(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotorEx.class, DeviceNames.transferMotor);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    private int getBallCount(){
        return BallCount.balls;
    }

    public Command updateTransfer = Commands.infinite(() -> {
        if (getBallCount() < SubsystemConstants.maxBalls) {
            motor.setPower(SubsystemConstants.transferIn);
        } else {
            motor.setPower(SubsystemConstants.transferHold);
        }
    });
}
