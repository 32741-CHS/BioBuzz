package org.firstinspires.ftc.teamcode.opmodes;

import static org.firstinspires.ftc.teamcode.configs.Globals.GOBILDA_5203_6000RPM;
import static org.firstinspires.ftc.teamcode.configs.Globals.SERVO_SMALL_BALL;
import static org.firstinspires.ftc.teamcode.configs.Globals.simpleTelemetry;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.configs.BotHardware;
import org.firstinspires.ftc.teamcode.configs.StandardKeyBinds;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.GamepadWrapper;
import org.firstinspires.ftc.teamcode.subsystems.SubsystemHandler;
import org.firstinspires.ftc.teamcode.subsystems.flywheels.NoAirFlywheel;
import org.firstinspires.ftc.teamcode.subsystems.flywheels.SimpleFeederAndFlywheel;
import org.firstinspires.ftc.teamcode.subsystems.goal_trackers.GoalTrackerSimple;

@TeleOp(name = "Simple Shooter TeleOp")
public class SimpleShooterTeleOp extends OpMode {
    private BotHardware botHardware;
    private SubsystemHandler allSubsystems;
    private Drivetrain drivetrain;
    private GoalTrackerSimple goalTrackerSimple;
    private SimpleFeederAndFlywheel simpleFeederAndFlywheel;
    private NoAirFlywheel fancyAdvancedFlywheel;


    @Override
    public void init() {
        // Pass all subsystems into the handler
        GamepadWrapper driverGamepad, shooterGamepad;

        allSubsystems = new SubsystemHandler(
                telemetry,
                (botHardware = new BotHardware(hardwareMap)),
                (driverGamepad = GamepadWrapper.newDriverGamepad(gamepad1)),
                (shooterGamepad = GamepadWrapper.newOperatorGamepad(gamepad2)),
                (drivetrain = new Drivetrain(0, 0, 0)),
                (goalTrackerSimple = new GoalTrackerSimple()),
                // (simpleFeederAndFlywheel = new SimpleFeederAndFlywheel(goalTrackerSimple)),
                (fancyAdvancedFlywheel = new NoAirFlywheel(goalTrackerSimple))
        );

        drivetrain.bindToGamepad(driverGamepad); // Passing gamepad should be avoided as much as possible...

        allSubsystems.init(botHardware);

        /// Key Binds
        new StandardKeyBinds(true, botHardware, drivetrain, driverGamepad, shooterGamepad);

        botHardware.intake.setPower(1);
        botHardware.feeder.setPower(1);
    }

    @Override
    public void loop() {
        botHardware.servo.setPosition(SERVO_SMALL_BALL);

        allSubsystems.update();

//        fancyAdvancedFlywheel.changeGoal(goalTrackerSimple.getDistance(), goalTrackerSimple.getXRadians());

        drivetrain.turnInput(goalTrackerSimple.getXRadians());

        /// Telemetry
        simpleTelemetry.addData("Actual Motor RPS", ((DcMotorEx) botHardware.flywheel).getVelocity() / GOBILDA_5203_6000RPM);
        simpleTelemetry.addData("[GoalTrackerSimple] getDistance", goalTrackerSimple.getDistance());
        simpleTelemetry.addData("[GoalTrackerSimple] getXRadians()", goalTrackerSimple.getXRadians());

    }
}