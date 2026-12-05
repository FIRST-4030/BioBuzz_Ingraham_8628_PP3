package org.firstinspires.ftc.teamcode.Robot;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.infinite;

import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

public abstract class RobotOpMode extends OpMode {
    protected Robot robot;

    @Override
    public void init() {
        Scheduler.reset();
        robot = new Robot(this);
        robot.gate.close();

        schedule(
                robot.limelight.periodic(),
                robot.armHinge.periodic(),
                robot.flipper.periodic(),
                robot.shooter.periodic(),
                infinite(robot.follower::update),
                infinite(robot::updateRunningAverages),
                infinite(robot::updateBotposeStorage)
        );
    }

    @Override
    public void start() {
        resetRuntime();
    }

    @Override
    public void init_loop() {
        Scheduler.execute();
        robot.telemetry.update();
    }

    @Override
    public void loop() {
        Scheduler.execute();
    }
}
