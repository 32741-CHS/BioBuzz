package org.firstinspires.ftc.teamcode.subsystems.flywheels;

import static org.firstinspires.ftc.teamcode.configs.Globals.FEEDER_POWER;
import static org.firstinspires.ftc.teamcode.configs.Globals.FLYWHEEL_ERROR_TOL;
import static org.firstinspires.ftc.teamcode.configs.Globals.GOBILDA_5203_6000RPM;
import static org.firstinspires.ftc.teamcode.configs.Globals.SERVO_BIG_BALL;
import static org.firstinspires.ftc.teamcode.configs.Globals.SERVO_SMALL_BALL;
import static org.firstinspires.ftc.teamcode.configs.Globals.simpleTelemetry;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.configs.BotHardware;
import org.firstinspires.ftc.teamcode.interfaces.Flywheel;
import org.firstinspires.ftc.teamcode.interfaces.GoalTracker;
import org.firstinspires.ftc.teamcode.interfaces.SubsystemBase;
import org.firstinspires.ftc.teamcode.utils.DataInterpolation;

public class SimpleFeederAndFlywheel implements SubsystemBase, Flywheel {
    public static final DataInterpolation distanceToSpeedLookUp =
            new DataInterpolation(
                    new double[][]{
                            {0.71, 37.0},
                            {1.4, 43.5},
                            {1.85, 52.5},
                            {2.85, 64.5},
                            {3.2, 70.1},
                            {3.45, 73.5}
                    });

    public boolean isFlywheelIdled = false;
    GoalTracker goalTrackerSimple;
    private DcMotorEx flywheel;
    private DcMotor feeder;
    private Servo servo;

    public SimpleFeederAndFlywheel(GoalTracker gts) {
        goalTrackerSimple = gts;
    }

    @Override
    public void init(BotHardware botHardware) {
        flywheel = (DcMotorEx) botHardware.flywheel;
        feeder = botHardware.feeder;
        servo = botHardware.servo;
    }


    @Override
    public void update() {
        flywheel.setVelocity((!isFlywheelIdled) ? getTargetRPS() * GOBILDA_5203_6000RPM : 0);
        simpleTelemetry.addData("AdvancedFlywheel RPS", getFlywheelRPS());
        simpleTelemetry.addData("AdvancedFlywheel Error", getFlywheelErrorRPS());
    }

    @Override
    public double getTargetRPS() {
        Double distance = goalTrackerSimple.getDistance();
        if (distance == null) return 0;
        if (Double.isNaN(distance) || Double.isInfinite(distance)) {
            return 0.0;
        }
        return distanceToSpeedLookUp.interpolate(distance);
    }

    double getFlywheelRPS() {
        return flywheel.getVelocity() / GOBILDA_5203_6000RPM;
    }

    double getFlywheelErrorRPS() {
        return getFlywheelRPS() - getTargetRPS();
    }

    @Override
    public double getRealRPS() {
        return 0;
    }

    public void requestReversedFeed() {
        feeder.setPower(-1);
    }

    public void requestFeed() {
        if (Math.abs(getFlywheelErrorRPS()) <= FLYWHEEL_ERROR_TOL)
            feeder.setPower(FEEDER_POWER);
        else feeder.setPower(0);
    }

    public void stopFeed() {
        feeder.setPower(0);
    }

    public void runFlywheel() {
        isFlywheelIdled = false;
    }

    public void idleFlywheel() {
        isFlywheelIdled = true;
    }

    public void servoToBigBall() {
        servo.setPosition(SERVO_BIG_BALL);
    }

    public void servoToSmallBall() {
        servo.setPosition(SERVO_SMALL_BALL);
    }
}
