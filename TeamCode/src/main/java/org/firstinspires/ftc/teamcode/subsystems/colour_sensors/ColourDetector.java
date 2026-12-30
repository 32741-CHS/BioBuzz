package org.firstinspires.ftc.teamcode.subsystems.colour_sensors;

import static org.firstinspires.ftc.teamcode.configs.Globals.simpleTelemetry;

import android.graphics.Canvas;
import android.graphics.Color;

import com.bylazar.camerastream.PanelsCameraStream;
import com.bylazar.configurables.annotations.Configurable;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.internal.camera.calibration.CameraCalibration;
import org.firstinspires.ftc.teamcode.configs.BotHardware;
import org.firstinspires.ftc.teamcode.configs.Globals;
import org.firstinspires.ftc.teamcode.interfaces.ColourSensor;
import org.firstinspires.ftc.teamcode.interfaces.SubsystemBase;
import org.firstinspires.ftc.teamcode.utils.positionals.Coordinate2D;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.VisionProcessor;
import org.opencv.core.Mat;

import java.util.HashMap;
import java.util.Map;

@Configurable
public final class ColourDetector implements SubsystemBase, ColourSensor {
    // config
    public static double NectarThreshold = 200.0;
    public static double PollenThreshold = 150.0;
    private final Map<WebcamName, PixelProcessor> processors = new HashMap<>();
    private final Map<WebcamName, VisionPortal> portals = new HashMap<>();
    private WebcamName insideCam;

    // always be sure to call this when possible
    // takes varargs (cam1, cam2, cam3) and not an array

    @Override
    public void init(BotHardware botHardware) {
        insideCam = botHardware.insideCam;
        WebcamName[] cams = {botHardware.insideCam};

        if (cams == null) return;

        for (WebcamName cam : cams) {
            if (cam == null || portals.containsKey(cam)) continue;

            PixelProcessor newprocessor = new PixelProcessor();
            VisionPortal newportal = new VisionPortal.Builder()
                    .setCamera(cam)
                    .addProcessor(newprocessor)
                    .enableLiveView(false)
                    .build();

            processors.put(cam, newprocessor);
            portals.put(cam, newportal);
        }
        PanelsCameraStream.INSTANCE.startStream(portals.get(cams[0]), 15);


    }

    @Override
    public void update() {

    }

    @Override
    public boolean isRedBall() {
        int color = getRGB(insideCam);
        return (Globals.NectarColor == BallColor.Red) & (Color.red(color) >= NectarThreshold);
    }

    // coord should be from (1, 1) to (0, 0) aka it takes percentages
    private int getRGB(WebcamName cam) {
        Coordinate2D coord = new Coordinate2D(0.5, 0.5);
        if (cam == null || coord == null) {
            return Color.BLACK;
        }

        PixelProcessor proc = processors.get(cam);
        if (proc == null) return Color.BLACK;

        proc.setCoordinates(coord.getX(), coord.getY());

        if (!proc.hasProcessedFrame()) return Color.BLACK;

        simpleTelemetry.addData("ColourDetector Color", proc.getLastColor());
        return proc.getLastColor();
    }

    @Override
    public boolean isBlueBall() {
        int color = getRGB(insideCam);
        return (Globals.NectarColor == BallColor.Blue) & (Color.blue(color) >= NectarThreshold);
    }

    @Override
    public boolean isYellowBall() {
        int color = getRGB(insideCam);
        return (Color.green(color) + Color.blue(color)) / 2.0f >= PollenThreshold;
    }

    private static class PixelProcessor implements VisionProcessor {
        private volatile Coordinate2D Coordinates = new Coordinate2D(0.5, 0.5);
        private volatile int lastColor = Color.BLACK;
        private volatile boolean processedFrame = false;

        public void setCoordinates(double normX, double normY) {
            normX = Math.max(0.0, Math.min(1.0, normX));
            normY = Math.max(0.0, Math.min(1.0, normY));
            Coordinates = new Coordinate2D(normX, normY);
        }

        public int getLastColor() {
            return lastColor;
        }

        @Override
        public void init(int width, int height, CameraCalibration calibration) {
            // Nothing needed here!
        }

        @Override
        public Object processFrame(Mat frame, long captureTimeNanos) {
            if (frame == null || frame.empty()
                    || frame.cols() <= 0
                    || frame.rows() <= 0
                    || frame.channels() < 3) {
                return null;
            }

            Coordinate2D target = Coordinates;
            // Convert percentages into exact pixel coordinates for whatever resolution is
            // running
            int x = (int) (target.getX() * frame.cols());
            int y = (int) (target.getY() * frame.rows());


            // Clamp values so they never go out of bounds if normX or normY is 1.0
            x = Math.max(0, Math.min(x, frame.cols() - 1));
            y = Math.max(0, Math.min(y, frame.rows() - 1));

            // Read the RGB values from the OpenCV Mat (FTC VisionPortal uses RGB format)
            double[] rgb = frame.get(y, x);
            if (rgb == null || rgb.length < 3) return null;

            // returns int as always
            lastColor = Color.rgb(
                    clampChannel(rgb[0]),
                    clampChannel(rgb[1]),
                    clampChannel(rgb[2])
            );
            processedFrame = true;

            return null;
        }

        private static int clampChannel(double value) {
            return (int) Math.max(0, Math.min(255, Math.round(value)));
        }

        @Override
        public void onDrawFrame(Canvas canvas, int onscreenWidth, int onscreenHeight,
                                float scaleBmpPxToCanvasPx, float scaleCanvasDensity, Object userContext) {
        }

        public boolean hasProcessedFrame() {
            return processedFrame;
        }
    }
}
