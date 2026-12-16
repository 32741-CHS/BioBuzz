package org.firstinspires.ftc.teamcode.subsystems.loggers;

import org.firstinspires.ftc.teamcode.configs.BotHardware;
import org.firstinspires.ftc.teamcode.interfaces.SubsystemBase;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.utils.GenericLogger;

import java.util.List;

public class PedroPositionLogger<T> implements SubsystemBase {
    private final Drivetrain drivetrain;
    private List<GenericLogger<Double>> loggers;

    public PedroPositionLogger(Drivetrain drivetrain) {
        this.drivetrain = drivetrain;
    }

    @Override
    public void init(BotHardware botHardware) {
        loggers = List.of(
                new GenericLogger<Double>("Position X", () -> drivetrain.getX()),
                new GenericLogger<Double>("Position Y", () -> drivetrain.getY()),
                new GenericLogger<Double>("Position Heading", () -> drivetrain.getHeading())
        );
    }

    @Override
    public void update() {
        for (GenericLogger<Double> log : loggers) log.update();
    }
}
