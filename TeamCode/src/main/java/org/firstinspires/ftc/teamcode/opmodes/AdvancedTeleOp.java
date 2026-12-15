package org.firstinspires.ftc.teamcode.opmodes;

import static org.firstinspires.ftc.teamcode.configs.Globals.simpleTelemetry;

import com.pedropathing.api.PoseFactory;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.configs.BotHardware;
import org.firstinspires.ftc.teamcode.configs.StandardKeyBinds;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.Feeder;
import org.firstinspires.ftc.teamcode.subsystems.GamepadWrapper;
import org.firstinspires.ftc.teamcode.subsystems.SubsystemHandler;
import org.firstinspires.ftc.teamcode.subsystems.flywheels.AdvancedFlywheel;
import org.firstinspires.ftc.teamcode.subsystems.goal_trackers.GoalTrackerAdvanced;
import org.firstinspires.ftc.teamcode.subsystems.turrets.TurretAdvanced;

@TeleOp(name = "(Advanced) BioBuzz TeleOp")
public class AdvancedTeleOp extends OpMode {
    private final PoseFactory poseFactory = PoseFactory.degrees();
    // EXAMPLE starting position. Replace with your actual position.
    GamepadWrapper driverGamepad, shooterGamepad;
    private BotHardware botHardware;
    private SubsystemHandler allSubsystems;
    private Drivetrain drivetrain;
    private AdvancedFlywheel advancedFlywheel;
    // private ColourDetector colourDetector;
    private TurretAdvanced turretAdvanced;
    private GoalTrackerAdvanced goaltracker;

    @Override
    public void init() {
        // Pass all subsystems into the handler
        Feeder feeder;
        allSubsystems = new SubsystemHandler(
                telemetry,
                (botHardware = new BotHardware(hardwareMap)),
                // (colourDetector = new ColourDetector()),
                (goaltracker = new GoalTrackerAdvanced()),
                (driverGamepad = GamepadWrapper.newDriverGamepad(gamepad1)),
                (shooterGamepad = GamepadWrapper.newOperatorGamepad(gamepad2)),
                (drivetrain = new Drivetrain(0, 0, 0)),

                (turretAdvanced = new TurretAdvanced(drivetrain)),
                (advancedFlywheel = new AdvancedFlywheel(/*, colourDetector*/)),
                (feeder = new Feeder(advancedFlywheel/*, colourDetector*/))
        );

        drivetrain.bindToGamepad(driverGamepad); // Passing gamepad should be avoided as much as possible...

        /// Key Binds
        new StandardKeyBinds(true, botHardware, drivetrain, driverGamepad, shooterGamepad);
    }

    @Override
    public void loop() {
        allSubsystems.update();

        // Telemetry
        simpleTelemetry.addData("[drivetrain] X", drivetrain.getX());
        simpleTelemetry.addData("[drivetrain] Y", drivetrain.getY());

        simpleTelemetry.addData(
                "[drivetrain] Heading",
                Math.toDegrees(drivetrain.getHeading())
        );

        // AdvancedFlywheel & TurretAdvanced
        if (goaltracker.getBest() != null) {
            double distanceToGoal = goaltracker.getDistance();
            double xRadians = goaltracker.getXRadians();
            double zRadians = goaltracker.getZRadians();
            if (turretAdvanced != null) {
                turretAdvanced.setHasGoal(true);
                turretAdvanced.changeGoal(distanceToGoal, xRadians, zRadians);
            }
            if (advancedFlywheel != null) {
                advancedFlywheel.changeGoal(distanceToGoal, zRadians);
            }
        } else {
            if (turretAdvanced != null) {
                turretAdvanced.setHasGoal(false);
            }
        }
    }
}