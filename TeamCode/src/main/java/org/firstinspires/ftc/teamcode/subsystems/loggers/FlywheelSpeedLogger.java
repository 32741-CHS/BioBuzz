package org.firstinspires.ftc.teamcode.subsystems.loggers;

import static org.firstinspires.ftc.teamcode.configs.Globals.GOBILDA_5203_6000RPM;

import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.configs.BotHardware;
import org.firstinspires.ftc.teamcode.interfaces.SubsystemBase;
import org.firstinspires.ftc.teamcode.utils.GenericLogger;

import java.util.List;

public class FlywheelSpeedLogger<T> implements SubsystemBase {
    private List<GenericLogger<Double>> loggers;
    private DcMotorEx flywheel;

    @Override
    public void init(BotHardware botHardware) {
        flywheel = (DcMotorEx) botHardware.flywheel;
        loggers = List.of(
                new GenericLogger<Double>("Flywheel Velocity (RPS)", () -> flywheel.getVelocity() / GOBILDA_5203_6000RPM),
                new GenericLogger<Double>("Flywheel Velocity (RPM)", () -> flywheel.getVelocity() / GOBILDA_5203_6000RPM * 60)
        );
    }

    @Override
    public void update() {
        for (GenericLogger<Double> log : loggers) log.update();
    }
}
