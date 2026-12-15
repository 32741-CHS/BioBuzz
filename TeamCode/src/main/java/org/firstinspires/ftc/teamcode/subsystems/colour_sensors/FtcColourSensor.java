package org.firstinspires.ftc.teamcode.subsystems.colour_sensors;

import static org.firstinspires.ftc.teamcode.configs.Globals.simpleTelemetry;

import com.bylazar.camerastream.PanelsCameraStream;
import com.bylazar.configurables.annotations.Configurable;

import org.firstinspires.ftc.teamcode.configs.BotHardware;
import org.firstinspires.ftc.teamcode.interfaces.ColourSensor;
import org.firstinspires.ftc.teamcode.interfaces.SubsystemBase;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.opencv.ImageRegion;
import org.firstinspires.ftc.vision.opencv.PredominantColorProcessor;

@Configurable
public class FtcColourSensor implements SubsystemBase, ColourSensor {

    private PredominantColorProcessor colorSensor;
    private PredominantColorProcessor.Result result;

    @Override
    public void init(BotHardware botHardware) {
        colorSensor = new PredominantColorProcessor.Builder()
                .setRoi(ImageRegion.asUnityCenterCoordinates(-1, 1, 1, -1))
                .setSwatches(
                        PredominantColorProcessor.Swatch.RED,
                        PredominantColorProcessor.Swatch.BLUE,
                        PredominantColorProcessor.Swatch.YELLOW,
                        PredominantColorProcessor.Swatch.BLACK,
                        PredominantColorProcessor.Swatch.WHITE
                )
                .build();

        // 2. Attach the processor to VisionPortal
        VisionPortal visionPortal = new VisionPortal.Builder()
                .setCamera(botHardware.insideCam)
                .addProcessor(colorSensor)
                .build();

        PanelsCameraStream.INSTANCE.startStream(visionPortal, 15);
    }

    @Override
    public void update() {
        result = colorSensor.getAnalysis();
        simpleTelemetry.addData("CamColourSensor", "Colour Classified: " + result.closestSwatch.toString());
    }

    @Override
    public boolean isRedBall() {
        return result.closestSwatch == PredominantColorProcessor.Swatch.RED;
    }

    public boolean isBlueBall() {
        return result.closestSwatch == PredominantColorProcessor.Swatch.BLUE;
    }

    @Override
    public boolean isYellowBall() {
        return result.closestSwatch == PredominantColorProcessor.Swatch.YELLOW;
    }
}
