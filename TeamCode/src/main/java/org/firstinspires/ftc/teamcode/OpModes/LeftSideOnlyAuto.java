package org.firstinspires.ftc.teamcode.OpModes;

import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.sequential;

import org.firstinspires.ftc.teamcode.Bot.AllianceStorage;
import org.firstinspires.ftc.teamcode.Bot.BotPoseStorage;
import org.firstinspires.ftc.teamcode.Bot.BotOpMode;
import org.firstinspires.ftc.teamcode.Pedro.Poses;

@com.qualcomm.robotcore.eventloop.opmode.Autonomous(name="Left side only")
public class LeftSideOnlyAuto extends BotOpMode {

    @Override
    public void init() { super.init(); }

    @Override
    public void init_loop() { super.init_loop(); }

    @Override
    public void start() {
        super.start();
        follower.setPose(Poses.leftStartingPose);

        sequential(
                sequential(
                        lowerArmAndStopCollecting(),
                        followLinear(Poses.leftStartingPose, Poses.leftHive),
                        raiseArmToCheckHive(),
                        waitUntil(limelight::seesLeftHive),
                        waitMs(500),
                        shoot(),

                        lowerArmAndStopCollecting(),
                        followLinear(Poses.leftHive, Poses.leftCorner),

                        waitForever()
                ).until(() -> getRuntime() > 25),
                lowerArmAndStopCollecting(),
                followLinear(Poses.leftCorner, Poses.leftPark)
        ).schedule();
    }

    @Override
    public void loop() { super.loop(); }

    @Override
    public void processTelemetry() {
        AllianceStorage.processTelemetry(telemetry);
        limelight.processTelemetry(telemetry);
        BotPoseStorage.processTelemetry(telemetry);
        armHinge.processTelemetry(telemetry);
        processShootingTelemetry();
    }
}
