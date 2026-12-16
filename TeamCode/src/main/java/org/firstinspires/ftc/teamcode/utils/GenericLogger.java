package org.firstinspires.ftc.teamcode.utils;

import static org.firstinspires.ftc.teamcode.configs.Globals.simpleTelemetry;

import java.util.function.Supplier;

public class GenericLogger<T> {
    private final String label;
    private final Supplier<T> valueGetter;

    public GenericLogger(String label, Supplier<T> valueGetter) {
        this.label = label;
        this.valueGetter = valueGetter;
    }

    public void update() {
        simpleTelemetry.addData(label, valueGetter.get());
    }
}
