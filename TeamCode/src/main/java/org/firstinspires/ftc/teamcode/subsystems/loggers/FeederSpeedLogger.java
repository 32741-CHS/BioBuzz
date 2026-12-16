package org.firstinspires.ftc.teamcode.subsystems.loggers;

import static org.firstinspires.ftc.teamcode.configs.Globals.GOBILDA_5203_312RPM;

import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.configs.BotHardware;
import org.firstinspires.ftc.teamcode.interfaces.SubsystemBase;
import org.firstinspires.ftc.teamcode.utils.GenericLogger;

import java.util.List;

public class FeederSpeedLogger<T> implements SubsystemBase {
    private List<GenericLogger<Double>> loggers;
    private DcMotorEx feeder;

    @Override
    public void init(BotHardware botHardware) {
        feeder = (DcMotorEx) botHardware.feeder;
        loggers = List.of(
                new GenericLogger<Double>("Feeder Velocity (RPS)", () -> feeder.getVelocity() / GOBILDA_5203_312RPM),
                new GenericLogger<Double>("Feeder Velocity (RPM)", () -> feeder.getVelocity() / GOBILDA_5203_312RPM * 60)
        );
    }

    @Override
    public void update() {
        for (GenericLogger<Double> log : loggers) log.update();
    }
}
