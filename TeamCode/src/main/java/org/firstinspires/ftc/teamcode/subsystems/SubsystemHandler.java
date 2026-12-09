package org.firstinspires.ftc.teamcode.subsystems;

import static com.pedropathing.ivy.commands.Commands.instant;

import static org.firstinspires.ftc.teamcode.configs.Globals.simpleTelemetry;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.configs.BotHardware;
import org.firstinspires.ftc.teamcode.configs.Globals;
import org.firstinspires.ftc.teamcode.subsystem_interfaces.SubsystemBase;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class SubsystemHandler implements SubsystemBase {
    private final SubsystemBase[] subsystems;
    private boolean alreadyInit = false;

    public SubsystemHandler(Telemetry telemetry, BotHardware botHardware, SubsystemBase... subsystems) {
        simpleTelemetry.registerFtcTelemetry(telemetry);
        this.subsystems = subsystems;
        init(botHardware);
    }

    @Override
    public void init(BotHardware botHardware) {
        if (!alreadyInit) {
            Scheduler.reset();
            forEverySubsystem(subsys -> subsys.init(botHardware));
            alreadyInit = true;
        }
    }

    @Override
    public void update() {
        Scheduler.execute();
        forEverySubsystem(SubsystemBase::update);
        Globals.simpleTelemetry.update();
        simpleTelemetry.update();
    }

    private void forEverySubsystem(Consumer<SubsystemBase> func) {
        for (SubsystemBase subsys : subsystems) {
            func.accept(subsys);
        }
    }

    public void schedule(Command command) {
        Scheduler.schedule(command);
    }

    public void schedule(Runnable func) {
        Scheduler.schedule(instant(func));

    }

    public void schedule(Runnable start, Runnable loop, BooleanSupplier done) {
        Scheduler.schedule(
                Command.build()
                        .setStart(start)
                        .setExecute(loop)
                        .setDone(done)
        );
    }
}
