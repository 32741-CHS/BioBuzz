package org.firstinspires.ftc.teamcode.externals.pedro;

// http://192.168.43.1:10158

// pinpoint is plugged into an I2C port other than port 0

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.pedropathing.tuning.autotune.Procedure;
import com.pedropathing.tuning.autotune.Tuner;

import org.firstinspires.ftc.teamcode.configs.PedroConstants;
import org.firstinspires.ftc.teamcode.externals.pedro.procedures.ForesightTuner;
import org.firstinspires.ftc.teamcode.externals.pedro.procedures.MecanumTuner;
import org.firstinspires.ftc.teamcode.externals.pedro.procedures.PinpointTuner;
import org.firstinspires.ftc.teamcode.externals.pedro.procedures.Tests;
import org.firstinspires.ftc.teamcode.externals.pedro.procedures.TwoWheelTuner;

public class Tuning {
    // Tuners go here
    @Tuner
    public static Procedure mecanumTuner() {
        return new MecanumTuner();
    }

    @Tuner
    public static Procedure pinpointTuner() {
        return new PinpointTuner();
    }

    /// UnComment when the constants file is set up.

    @Tuner
    public static Procedure foresightTuner() {
        return new ForesightTuner((hardwareMap) -> new PinpointLocalizer(hardwareMap, PedroConstants.localizerConfig), (hardwareMap) -> new Mecanum(hardwareMap, PedroConstants.drivetrainConfig));
    }

    @Tuner
    public static Procedure twoWheelTuner() {
        return new TwoWheelTuner();
    }

    @Tuner
    public static Procedure tests() {
        return new Tests(
                hardwareMap -> new Mecanum(hardwareMap, PedroConstants.drivetrainConfig),
                hardwareMap -> new PinpointLocalizer(hardwareMap, PedroConstants.localizerConfig),
                () -> new Foresight(PedroConstants.foresightConfig)
        );
    }

}
