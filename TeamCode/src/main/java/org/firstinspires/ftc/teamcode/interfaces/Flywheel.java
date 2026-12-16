package org.firstinspires.ftc.teamcode.interfaces;

import static org.firstinspires.ftc.teamcode.configs.Globals.FLYWHEEL_ERROR_TOL;

public interface Flywheel {
    default double getTargetRPM() {
        return getTargetRPS() * 60;
    }

    double getTargetRPS();

    default double getRealRPM() {
        return getRealRPS() * 60;
    }

    double getRealRPS();

    default boolean isReadyForFeed() {
        return getErrorRPM() < FLYWHEEL_ERROR_TOL;
    }

    default double getErrorRPM() {
        return getErrorRPS() * 60;
    }

    default double getErrorRPS() {
        return getTargetRPS() - getRealRPS();
    }

}
