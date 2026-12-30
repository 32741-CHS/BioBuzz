package org.firstinspires.ftc.teamcode.subsystems.goal_trackers;

import static org.firstinspires.ftc.teamcode.configs.Globals.isRedAlliance;
import static org.firstinspires.ftc.teamcode.configs.Globals.simpleTelemetry;

import androidx.annotation.Nullable;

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
public class GoalTrackerAdvanced implements SubsystemBase, GoalTracker {
    // config
    private AprilTagProcessor aprilTag;
    private @Nullable Double distanceToGoal = null;
    private @Nullable Double xRadians = null;
    private @Nullable Double zRadians = null;

    @Override
    public void init(BotHardware botHardware) {
        if (botHardware == null || botHardware.vision == null) return;

        aprilTag = new AprilTagProcessor.Builder()
                .build();

        VisionPortal visionPortal = new VisionPortal.Builder()
                .setCamera(botHardware.vision)
                .addProcessor(aprilTag)
                .enableLiveView(false)
                .build();
        PanelsCameraStream.INSTANCE.startStream(visionPortal, 30);
    }

    @Override
    public void update() {
        simpleTelemetry.addData("GoalTrackerAdvanced AprilTagProcessor", aprilTag != null);
        if (aprilTag == null) return;

        distanceToGoal = null;
        xRadians = null;
        zRadians = null;

        @Nullable AprilTagDetection best = null;

        simpleTelemetry.addData("GoalTrackerAdvanced Detections", aprilTag.getDetections());

        for (AprilTagDetection detection : aprilTag.getDetections()) {
            if (detection == null || detection.ftcPose == null)
                continue;

            String name = getTagName(detection);

            // Alliance filtering if name metadata exists
            if (name != null) {
                if (isRedAlliance && !name.startsWith("RED"))
                    continue;

                if (!isRedAlliance && !name.startsWith("BLUE"))
                    continue;
            }

            // Reject upside-down tags
            if (Math.abs(detection.ftcPose.roll) >= 90)
                continue;

            // Prioritise multi-tag Cluster detections for higher accuracy, or choose closest
            boolean isCluster = detection instanceof AprilTagClusterDetection;
            boolean bestIsCluster = best instanceof AprilTagClusterDetection;

            if (best == null || (isCluster && !bestIsCluster) || (isCluster == bestIsCluster && detection.ftcPose.range < best.ftcPose.range)) {
                best = detection;
            }
        }

        if (best == null) {
            simpleTelemetry.addData("GoalTrackerAdvanced Best", "Not found");
            xRadians = null;
            return;
        } else {
            simpleTelemetry.addData("GoalTrackerAdvanced Best", "Found");
        }

        simpleTelemetry.addData("GoalTrackerAdvanced Best", best);

        distanceToGoal = best.ftcPose.range / 100 * 2.54; // Convert from inch to metres
        xRadians = Math.toRadians(best.ftcPose.bearing);
        zRadians = Math.toRadians(best.ftcPose.elevation);

        simpleTelemetry.addData("GoalTrackerAdvanced Distance", distanceToGoal);
        simpleTelemetry.addData("GoalTrackerAdvanced xRadians", xRadians);
        simpleTelemetry.addData("GoalTrackerAdvanced zRadians", zRadians);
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

    @Override
    public Double getDistance() {
        return distanceToGoal;
    }

    @Override
    public Double getXRadians() {
        return xRadians;
    }

    @Override
    public Double getZRadians() {
        return zRadians;
    }
}
