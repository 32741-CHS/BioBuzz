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

@Autonomous(name = "Auto6FullLap", group = "Autonomous")
public class Auto6FullLap extends LinearOpMode {

    private final PoseFactory poseFactory = PoseFactory.degrees();
    private final Pose start = poseFactory.of(25.507, 20.9491, 90);
    private final Pose path1 = poseFactory.of(110.5114, 106.5934, 180);
    private final Pose path1Control1 = poseFactory.of(6.2515, 141.5, 0);
    private final Pose point2 = poseFactory.of(24.5728, 39.2986, 159.449);
    private final Pose point2Control1 = poseFactory.of(123.1269, 2.3506, 0);
    private final Pose point3Start = poseFactory.of(24.5728, 39.2986, 0);
    private final Pose point3 = poseFactory.of(25.2187, 20.5851, 90);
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
                follow(follower, path3())
        );
    }

    public Path path1() {
        return Paths.curve(start, path1Control1, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.curve(path1, point2Control1, point2).tangent();
    }

    public Path path3() {
        return Paths.line(point3Start, point3).linear(point3Start, point3);
    }
}
