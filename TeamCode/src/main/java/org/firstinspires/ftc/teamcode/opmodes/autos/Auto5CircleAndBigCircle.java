package org.firstinspires.ftc.teamcode.opmodes.autos;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.configs.PedroConstants;

@Autonomous(name = "Auto5CircleAndBigCircle", group = "Autonomous")
public class Auto5CircleAndBigCircle extends LinearOpMode {

    private final PoseFactory poseFactory = PoseFactory.degrees();
    private final Pose start = poseFactory.of(39.9181, 20.5314, 90);
    private final Pose path1 = poseFactory.of(39.8233, 21.0707, 271);
    private final Pose point2Start = poseFactory.of(39.8233, 21.0707, 271);
    private final Pose point2 = poseFactory.of(39.8341, 20.3384, 91);
    private final Pose point3 = poseFactory.of(34.3833, 26.7784, 130.2443);
    private final Pose point4 = poseFactory.of(49.9687, 26.865, 56.9816);
    private final Pose point4Control1 = poseFactory.of(41.7145, 14.1635, 0);
    private final Pose point5 = poseFactory.of(49.0377, 16.2897, 22.336);
    private final Pose point5Control1 = poseFactory.of(29.9256, 34.7262, 0);
    private final Pose point5Control2 = poseFactory.of(24.1995, 6.0845, 0);
    private final Pose point6Start = poseFactory.of(49.0377, 16.2897, 0);
    private final Pose point6 = poseFactory.of(39.3841, 20.3838, 90);
    private Follower follower;

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = PedroConstants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                follow(follower, path1()),
                follow(follower, path2()),
                follow(follower, path3()),
                follow(follower, path4()),
                follow(follower, path5()),
                follow(follower, path6())
        );
    }

    public Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.line(point2Start, point2).linear(point2Start, point2);
    }

    public Path path3() {
        return Paths.line(point2, point3).tangent();
    }

    public Path path4() {
        return Paths.curve(point3, point4Control1, point4).tangent();
    }

    public Path path5() {
        return Paths.curve(point4, point5Control1, point5Control2, point5).tangent();
    }

    public Path path6() {
        return Paths.line(point6Start, point6).linear(point6Start, point6);
    }
}
