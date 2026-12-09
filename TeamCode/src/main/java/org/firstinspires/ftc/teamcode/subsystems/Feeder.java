package org.firstinspires.ftc.teamcode.subsystems;

import static org.firstinspires.ftc.teamcode.configs.Globals.FEEDER_POWER;
import static org.firstinspires.ftc.teamcode.configs.Globals.simpleTelemetry;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.configs.BotHardware;
import org.firstinspires.ftc.teamcode.subsystem_interfaces.SubsystemBase;
import org.firstinspires.ftc.teamcode.subsystems.colour_sensors.BallSize;
import org.firstinspires.ftc.teamcode.subsystems.flywheels.AdvancedFlywheel;
import org.firstinspires.ftc.teamcode.utils.MotorBasicActions;

@Configurable
public class Feeder implements SubsystemBase, MotorBasicActions {
    public static double NECTAR_SERVO_POS = 0.0;
    public static double POLLEN_SERVO_POS = 0.45;
    private final AdvancedFlywheel advancedFlywheel;
    // private final ColourDetector colourDetector;
    private double desiredPower = 0;
    private boolean reverseMode = false;
    private DcMotor feeder;
    private Servo servo;
    // private WebcamName insideCam;
    private BallSize currentBallSize = BallSize.Big;

    public Feeder(AdvancedFlywheel advancedFlywheel) {
        this.advancedFlywheel = advancedFlywheel;
        // this.colourDetector = colourDetector;
    }

    @Override
    public void init(BotHardware botHardware) {
        feeder = botHardware.feeder;
        servo = botHardware.servo;
        // insideCam = botHardware.insideCam;
        applyServoPosition();
    }

    @Override
    public void update() {
        /*
        if (colourDetector == null && insideCam == null) return;
        Globals.BallSize detectedType = colourDetector.getBallType(insideCam);
        if (detectedType != Globals.BallSize.None) {
            setBallType(detectedType);
        }
        */

        feeder.setPower(desiredPower);
        applyServoPosition();

        simpleTelemetry.addData("Feeder Power", reverseMode ? -FEEDER_POWER : FEEDER_POWER);
        simpleTelemetry.addData("AdvancedFlywheel ready to feed?", advancedFlywheel.isReadyForFeed());
        simpleTelemetry.addData("Ball Type", currentBallSize.name());
        if (servo != null) {
            simpleTelemetry.addData("Pusher Servo Position", servo.getPosition());
        }
    }

    private void applyServoPosition() {
        if (servo == null) return;
        double targetPos = (currentBallSize == BallSize.Small) ? POLLEN_SERVO_POS : NECTAR_SERVO_POS;
        servo.setPosition(targetPos);
    }

    public void setBallType(BallSize type) {
        this.currentBallSize = type;
        applyServoPosition();
    }

    public BallSize getCurrentBallType() {
        return currentBallSize;
    }

    public void tryRunMotorIfReady() {
        if (advancedFlywheel.isReadyForFeed()) {
            /// Make servo go to correct position based on ball size
            desiredPower = reverseMode ? -FEEDER_POWER : FEEDER_POWER;
        }
    }

    public void stopMotor() {
        desiredPower = 0;
    }

    public void reverseMode() {
        reverseMode = true;
    }

    public void deactivateReverseMode() {
        reverseMode = false;
    }
}
