package org.firstinspires.ftc.teamcode.subsystem_interfaces;

import org.firstinspires.ftc.teamcode.configs.BotHardware;

public interface SubsystemBase {
    void init(BotHardware botHardware);

    void update();
}
