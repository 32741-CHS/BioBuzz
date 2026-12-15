package org.firstinspires.ftc.teamcode.subsystems.flywheels;

import static org.firstinspires.ftc.teamcode.configs.Globals.GOBILDA_5203_6000RPM;
import static java.lang.Math.cos;
import static java.lang.Math.pow;
import static java.lang.Math.sqrt;
import static java.lang.Math.tan;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.configs.BotHardware;
import org.firstinspires.ftc.teamcode.interfaces.Flywheel;
import org.firstinspires.ftc.teamcode.interfaces.GoalTracker;
import org.firstinspires.ftc.teamcode.interfaces.SubsystemBase;

@Configurable
public class NoAirFlywheel implements SubsystemBase, Flywheel {
    public static double adjustmentConst = 0.95;
    private final GoalTracker goalTracker;
    private double desiredRPS;
    private DcMotorEx flywheel;

    public NoAirFlywheel(GoalTracker goalTracker) {
        this.goalTracker = goalTracker;
    }

    @Override
    public void init(BotHardware botHardware) {
        flywheel = (DcMotorEx) botHardware.flywheel;
    }

    @Override
    public void update() {
        double ZRadians = goalTracker.getZRadians();
        double heightOfGoal = Math.sin(ZRadians) * goalTracker.getDistance();
        double distanceToGoal = Math.cos(ZRadians) * goalTracker.getDistance();
        double shootAngleSmallBall = Math.toRadians(65);
        double g = 9.81;
        double r = 0.096;
        double rotationToLinear = 1 / r;// 60 / (2 * PI * r);
        double mathP1 = 2 * pow(cos(shootAngleSmallBall), 2) * tan(shootAngleSmallBall) * distanceToGoal - 2 * pow(cos(shootAngleSmallBall), 2) * heightOfGoal;
        desiredRPS = (adjustmentConst) * rotationToLinear * sqrt(g * distanceToGoal * distanceToGoal / mathP1);
        flywheel.setVelocity(desiredRPS * GOBILDA_5203_6000RPM);
    }

    @Override
    public double getTargetRPS() {
        return desiredRPS;
    }

    @Override
    public double getRealRPS() {
        return flywheel.getVelocity() * GOBILDA_5203_6000RPM;
    }
}
