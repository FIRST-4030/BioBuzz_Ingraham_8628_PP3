package org.firstinspires.ftc.teamcode.OpModes;

import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.Bot.Alliance;
import org.firstinspires.ftc.teamcode.Bot.AllianceStorage;
import org.firstinspires.ftc.teamcode.Bot.BotPoseStorage;
import org.firstinspires.ftc.teamcode.HardwareSubsystems.Limelight;
import org.firstinspires.ftc.teamcode.Bot.BotOpMode;
import org.firstinspires.ftc.teamcode.Pedro.Poses;

import java.util.Locale;

@com.qualcomm.robotcore.eventloop.opmode.Autonomous(name="Left side only")
public class LeftSideOnlyAuto extends BotOpMode {

    @Override
    public void init() {
        super.init();
    }

    @Override
    public void init_loop() {
        controlHub.processBotIdentificationTelemetry(telemetry);
        AllianceStorage.initLoopProcess(telemetry, gamepad1);
        super.init_loop();
    }

    @Override
    public void start() {
        super.start();
        follower.setPose(Poses.leftStartingPose);

        sequential(
                sequential(
                        followLinear(Poses.leftStartingPose, Poses.leftHive),
                        raiseArmToCheckHive(),
                        waitUntilSeesLeftHive(),
                        waitMs(500),
                        shoot(),

                        lowerArmAndStopCollecting(),
                        followLinear(Poses.leftHive, Poses.leftCorner),

                        waitUntil(() -> false) // Just sit and wait
                ).until(() -> getRuntime() > 25),
                parallel(
                        followLinear(Poses.leftCorner, Poses.leftPark),
                        waitMs(200).then(lowerArmAndStopCollecting())
                )
        ).schedule();
    }

    @Override
    public void loop() {
        super.loop();
    }

    @Override
    public void processTelemetry() {
        AllianceStorage.processTelemetry(telemetry);
        limelight.processTelemetry(telemetry);
        BotPoseStorage.processTelemetry(telemetry);
        armHinge.processTelemetry(telemetry);
        processShootingTelemetry(telemetry);
        limelight.processTelemetry(telemetry);

        telemetry.update();
    }

    // --- Ivy ---

    Command waitUntilSeesLeftHive() {
        return waitUntil(() ->
            limelight.canSeeHiveCell(Limelight.HiveCell.BLUE_AUDIENCE) ||
                    limelight.canSeeHiveCell(Limelight.HiveCell.RED_SCORING)
        );
    }
}
