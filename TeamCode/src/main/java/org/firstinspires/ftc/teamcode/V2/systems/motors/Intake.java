package org.firstinspires.ftc.teamcode.V2.systems.motors;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.V2.systems.utils.RobotConstants.*;
import org.firstinspires.ftc.teamcode.V2.systems.utils.BallCount;

public class Intake {
    DcMotorEx motor;

    public Intake(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotorEx.class, DeviceNames.intakeMotor);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    private int getBallCount(){
        return BallCount.balls;
    }

    public Command updateIntake = Commands.infinite(() -> {
        if (getBallCount() < SubsystemConstants.maxBalls) {
            motor.setPower(SubsystemConstants.intakeIn);
        } else {
            motor.setPower(SubsystemConstants.intakeIdle);
        }
    });
}
