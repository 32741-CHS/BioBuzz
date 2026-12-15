package org.firstinspires.ftc.teamcode.subsystems.flywheels;

public interface Flywheel {
    default double getTargetRPM() {
        return getTargetRPS() * 60;
    }

    double getTargetRPS();

    default double getRealRPM() {
        return getRealRPS() * 60;
    }

    double getRealRPS();

    default double getErrorRPM() {
        return getErrorRPS() * 60;
    }

    default double getErrorRPS() {
        return getTargetRPS() - getRealRPS();
    }

}
