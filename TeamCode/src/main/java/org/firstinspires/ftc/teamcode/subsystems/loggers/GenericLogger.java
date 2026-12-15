package org.firstinspires.ftc.teamcode.subsystems.loggers;

import static org.firstinspires.ftc.teamcode.configs.Globals.simpleTelemetry;

import org.firstinspires.ftc.teamcode.configs.BotHardware;
import org.firstinspires.ftc.teamcode.interfaces.SubsystemBase;

import java.util.function.Supplier;

public class GenericLogger<T> implements SubsystemBase {
    private String label;
    private Supplier<T> valueGetter;

    protected void initLogger(String label, Supplier<T> valueGetter) {
        this.label = label;
        this.valueGetter = valueGetter;
    }

    @Override
    public void init(BotHardware botHardware) {

    }

    @Override
    public void update() {
        simpleTelemetry.addData(label, valueGetter.get());
    }
}
