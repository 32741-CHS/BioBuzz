package org.firstinspires.ftc.teamcode.subsystems.goal_trackers;

import static org.firstinspires.ftc.teamcode.configs.Globals.isRedAlliance;
import static org.firstinspires.ftc.teamcode.configs.Globals.simpleTelemetry;

import com.bylazar.camerastream.PanelsCameraStream;
import com.bylazar.configurables.annotations.Configurable;

import org.firstinspires.ftc.teamcode.configs.BotHardware;
import org.firstinspires.ftc.teamcode.interfaces.GoalTracker;
import org.firstinspires.ftc.teamcode.interfaces.SubsystemBase;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

@Configurable
public class GoalTrackerUsingPedro implements SubsystemBase, GoalTracker {
    private AprilTagProcessor aprilTag;
    private VisionPortal visionPortal;
    private double distanceToGoal = Double.NaN;
    private double xHeading = Double.NaN;
    private double zHeading = Double.NaN;

    @Override
    public void init(BotHardware botHardware) {
        if (botHardware == null || botHardware.vision == null) {
            simpleTelemetry.addData("(SIMPLE SHOOTER) ERROR! NO VISION ", 1);
            return;
        }

        aprilTag = new AprilTagProcessor.Builder()
                .build();

        visionPortal = new VisionPortal.Builder()
                .setCamera(botHardware.vision)
                .addProcessor(aprilTag)
                .enableLiveView(false)
                .build();

        PanelsCameraStream.INSTANCE.startStream(visionPortal, 15);
    }

    @Override
    public void update() {
        if (aprilTag == null) return;
        xHeading = 0;
        zHeading = 0;

        AprilTagDetection best = null;

        for (AprilTagDetection detection : aprilTag.getDetections()) {
            if (detection == null || detection.ftcPose == null) continue;

            String name = getTagName(detection);

            // Alliance filtering if name metadata exists
            if (name != null) {
                if (isRedAlliance && !name.startsWith("RED")) continue;
                if (!isRedAlliance && !name.startsWith("BLUE")) continue;
            }

            // Reject upside-down tags
            if (Math.abs(detection.ftcPose.roll) >= 90) continue;

            // Prioritize multi-tag Cluster detections for higher accuracy, or choose closest
            boolean isCluster = detection instanceof AprilTagClusterDetection;
            boolean bestIsCluster = best instanceof AprilTagClusterDetection;

            if (best == null || (isCluster && !bestIsCluster) || (isCluster == bestIsCluster && detection.ftcPose.range < best.ftcPose.range)) {
                best = detection;
            }
        }

        if (best == null) return;

        distanceToGoal = best.ftcPose.range / 100 * 2.54; // In metres
        xHeading = Math.toRadians(best.ftcPose.bearing);
        zHeading = Math.toRadians(best.ftcPose.elevation);

        simpleTelemetry.addData("GoalTrackerAdvanced Distance", distanceToGoal);
    }

    private String getTagName(AprilTagDetection detection) {
        if (detection instanceof AprilTagSingleDetection) {
            AprilTagSingleDetection single = (AprilTagSingleDetection) detection;
            return single.metadata != null ? single.metadata.name : null;
        } else if (detection instanceof AprilTagClusterDetection) {
            AprilTagClusterDetection cluster = (AprilTagClusterDetection) detection;
            return cluster.metadata != null ? cluster.metadata.name : null;
        }
        return null;
    }

    public Double getDistance() {
        return distanceToGoal;
    }

    public Double getXRadians() {
        return xHeading;
    }

    public Double getZRadians() {
        return zHeading;
    }
}
