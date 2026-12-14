package org.firstinspires.ftc.teamcode.V2.systems.motors

import com.bylazar.field.PanelsField
import com.pedropathing.ivy.Command
import com.pedropathing.ivy.commands.Commands
import com.pedropathing.math.Pose
import org.firstinspires.ftc.teamcode.V2.systems.utils.GoalTracker
import org.firstinspires.ftc.teamcode.V2.systems.utils.RobotConstants.*
import kotlin.math.cos
import kotlin.math.sin

class PanelsThing constructor(val goalTracker: GoalTracker, val turret: Turret){
    val panelsField = PanelsField.field
    init {
        panelsField.setOffsets(PanelsField.presets.PEDRO_PATHING)
    }

    fun getRobotPose(): Pose {
        return goalTracker.robotPose!!
    }

    fun getTurretPose(robotPose: Pose): Pose {
        val x: Double = robotPose.x()
        val y: Double = robotPose.y()
        val heading: Double = turret.turretHeading
        return Pose(x, y, heading)
    }

    fun drawRobot(robotPose: Pose) {
        val x: Double = robotPose.x()
        val y: Double = robotPose.y()
//        var flPose: Pose
//        var frPose: Pose
//        var blPose: Pose
//        var brPose: Pose
        val heading: Double = robotPose.heading()

        // make better in the future if you want/need

        panelsField.moveCursor(x, y)
        panelsField.circle(SubsystemConstants.robotLength)
        panelsField.line(x + cos(heading), y + sin(heading))
    }

    fun drawTurret(turretPose: Pose) {
        val x: Double = turretPose.x()
        val y: Double = turretPose.y()
        val heading: Double = turretPose.heading()

        panelsField.moveCursor(x, y)
        panelsField.circle(4.0)
        panelsField.line(x + cos(heading), y + sin(heading))
    }

    fun drawBobot(){
        val robotPose: Pose = getRobotPose()
        val turretPose: Pose = getTurretPose(robotPose)

        drawRobot(robotPose)
        drawTurret(turretPose)
        panelsField.update()
    }

    fun updatePanels(): Command{
        return Commands.infinite { drawBobot() }
    }
}