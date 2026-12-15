package org.firstinspires.ftc.teamcode.subsystems.turrets;

import static org.firstinspires.ftc.teamcode.configs.Globals.simpleTelemetry;

import com.bylazar.configurables.annotations.Configurable;

import org.firstinspires.ftc.teamcode.configs.BotHardware;
import org.firstinspires.ftc.teamcode.interfaces.SubsystemBase;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.utils.PID_and_KalmanFilter;
import org.firstinspires.ftc.teamcode.utils.Vector2D;

@Configurable
public class TurretAdvanced implements SubsystemBase {
    // Config
    public static double ANGLE_TOLERANCE = Math.toRadians(1.0);
    public static boolean AllowAutoRotate = true;
    public static double IMUHeadingOffset = 0.0;
    public static double CameraOffsetX = 0.0; // inches forward/backward from center
    public static double CameraOffsetY = 0.0; // inches left/right from center
    private final Drivetrain drivetrain;
    private final PID_and_KalmanFilter pid = new PID_and_KalmanFilter();
    private double CurrentRotation = 0;
    private Vector2D CurrentGoalPosition = null;
    private boolean HasGoal = false;

    public TurretAdvanced(Drivetrain dt) {
        this.drivetrain = dt;
    }

    public void changeRotation(double rotation) {
        CurrentRotation = rotation;
    }

    public void setHasGoal(boolean val) {
        HasGoal = val;
    }

    public void changeGoal(double distance, double xradians, double zradians) {
        changeGoal(distance, xradians);
    }

    /**
     * Calculates absolute field coordinates from camera relative distance and bearing.
     *
     * @param distance       Distance to goal
     * @param bearingRadians Bearing angle from camera in radians
     */
    public void changeGoal(double distance, double bearingRadians) {
        if (drivetrain == null) return;
        HasGoal = true;

        double robotX = drivetrain.getX();
        double robotY = drivetrain.getY();
        double robotHeading = drivetrain.getHeading() - IMUHeadingOffset;

        // Calculate camera position on the field accounting for body-frame offset (CameraOffsetX, CameraOffsetY)
        double camX = robotX + CameraOffsetX * Math.cos(robotHeading) - CameraOffsetY * Math.sin(robotHeading);
        double camY = robotY + CameraOffsetX * Math.sin(robotHeading) + CameraOffsetY * Math.cos(robotHeading);

        // FTC bearing: positive = right (clockwise). Field heading increases counter-clockwise.
        double fieldAngleToGoal = robotHeading - bearingRadians;

        double goalX = camX + distance * Math.cos(fieldAngleToGoal);
        double goalY = camY + distance * Math.sin(fieldAngleToGoal);

        CurrentGoalPosition = new Vector2D(goalX, goalY);
    }

    public void changeGoal(Vector2D fieldPosition) {
        if (fieldPosition == null)
            return;
        HasGoal = true;
        CurrentGoalPosition = fieldPosition;
    }

    @Override
    public void init(BotHardware botHardware) {

    }

    @Override
    public void update() {
        if (!AllowAutoRotate) return;
        if (drivetrain == null || drivetrain.getFollower() == null || CurrentGoalPosition == null)
            return;
        if (!HasGoal) {
            drivetrain.turnInput(0);
            return;
        }

        CurrentRotation = drivetrain.getHeading() - IMUHeadingOffset;
        simpleTelemetry.addData("TurretAdvanced Rotation", CurrentRotation);

        double dx = CurrentGoalPosition.x - drivetrain.getX();
        double dy = CurrentGoalPosition.y - drivetrain.getY();
        double targetHeading = Math.atan2(dy, dx);

        double turnPower = calcTurnPower(targetHeading);
        drivetrain.turnInput(-turnPower);
    }

    private double calcTurnPower(double target) {
        // get anglewrapping to prevent 360 spin when crossing rear boundary
        double angleError = Math.atan2(
                Math.sin(target - CurrentRotation),
                Math.cos(target - CurrentRotation)
        );

        double angleRange = Math.toRadians(0.25);
        if (Math.abs(angleError) <= ANGLE_TOLERANCE) return 0;
        return pid.PIDangle(0, (float) angleError);
    }

}
