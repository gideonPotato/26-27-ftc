package org.firstinspires.ftc.teamcode.V2.systems.utils;

public final class BallCount {
    public static int balls = 0;
    public static void reset(){
        setBallCount(0);
    }
    public static void setBallCount(int number) {
        balls = number;
    }
}
