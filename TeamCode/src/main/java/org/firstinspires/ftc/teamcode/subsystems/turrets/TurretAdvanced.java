package org.firstinspires.ftc.teamcode.subsystems.turrets;

import static org.firstinspires.ftc.teamcode.configs.Globals.simpleTelemetry;

import androidx.annotation.Nullable;

import com.bylazar.configurables.annotations.Configurable;

import org.firstinspires.ftc.teamcode.configs.BotHardware;
import org.firstinspires.ftc.teamcode.interfaces.GoalTracker;
import org.firstinspires.ftc.teamcode.interfaces.SubsystemBase;
import org.firstinspires.ftc.teamcode.interfaces.Turret;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.utils.PID_and_KalmanFilter;
import org.firstinspires.ftc.teamcode.utils.positionals.Coordinate2D;

@Configurable
public class TurretAdvanced implements SubsystemBase, Turret {
    // Config
    public static double ANGLE_TOLERANCE = Math.toRadians(1.0);
    public static double IMUHeadingOffset = 0.0;
    public static double CameraOffsetX = 0.0; // inches forward/backward from center
    public static double CameraOffsetY = 0.0; // inches left/right from center
    public final GoalTracker goalTracker;
    private final Drivetrain drivetrain;
    private final PID_and_KalmanFilter pid = new PID_and_KalmanFilter();
    public boolean autoAim = true;
    private double CurrentRotation = 0;

    private @Nullable Coordinate2D CurrentGoalPosition = null;
    private boolean hasGoal = false;

    public TurretAdvanced(GoalTracker goalTracker, Drivetrain dt) {
        this.goalTracker = goalTracker;
        this.drivetrain = dt;
    }

    public void setHasGoal(boolean val) {
        hasGoal = val;
    }

    public void changeGoal(Coordinate2D fieldPosition) {
        if (fieldPosition == null)
            return;
        hasGoal = true;
        CurrentGoalPosition = fieldPosition;
    }

    @Override
    public void init(BotHardware botHardware) {

    }

    @Override
    public void update() {
        updateGoalPos();
        if (!autoAim) return;
        if (drivetrain.getFollower() == null || CurrentGoalPosition == null)
            return;
        if (!hasGoal) {
            drivetrain.turnInput(0);
            return;
        }

        CurrentRotation = drivetrain.getHeading() - IMUHeadingOffset;
        simpleTelemetry.addData("TurretAdvanced Rotation", CurrentRotation);

        double dx = CurrentGoalPosition.getX() - drivetrain.getX();
        double dy = CurrentGoalPosition.getY() - drivetrain.getY();
        double targetHeading = Math.atan2(dy, dx);

        double turnPower = calcTurnPower(targetHeading);
        drivetrain.turnInput(-turnPower);
    }

    /**
     * Calculates absolute field coordinates from camera relative distance and bearing.
     */
    private void updateGoalPos() {
        Double distance = goalTracker.getDistance();
        Double xRadians = goalTracker.getXRadians();
        hasGoal = false;

        if (distance == null || xRadians == null) return;

        hasGoal = true;

        double robotX = drivetrain.getX();
        double robotY = drivetrain.getY();
        double robotHeading = drivetrain.getHeading() - IMUHeadingOffset;

        // Calculate camera position on the field accounting for body-frame offset (CameraOffsetX, CameraOffsetY)
        double camX = robotX + CameraOffsetX * Math.cos(robotHeading) - CameraOffsetY * Math.sin(robotHeading);
        double camY = robotY + CameraOffsetX * Math.sin(robotHeading) + CameraOffsetY * Math.cos(robotHeading);

        // FTC bearing: positive = right (clockwise). Field heading increases counter-clockwise.
        double fieldAngleToGoal = robotHeading - xRadians;

        double goalX = camX + distance * Math.cos(fieldAngleToGoal);
        double goalY = camY + distance * Math.sin(fieldAngleToGoal);

        CurrentGoalPosition = new Coordinate2D(goalX, goalY);
    }

    private double calcTurnPower(double target) {
        // get angle wrapping to prevent 360 spin when crossing rear boundary
        double angleError = Math.atan2(
                Math.sin(target - CurrentRotation),
                Math.cos(target - CurrentRotation)
        );

        double angleRange = Math.toRadians(0.25);
        if (Math.abs(angleError) <= ANGLE_TOLERANCE) return 0;
        return pid.PIDangle(0, (float) angleError);
    }

    @Override
    public void activateAutoAim() {
        autoAim = true;
    }

    @Override
    public void deactivateAutoAim() {
        autoAim = false;
    }
}
