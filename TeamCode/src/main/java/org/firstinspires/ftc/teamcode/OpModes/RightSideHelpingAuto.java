package org.firstinspires.ftc.teamcode.OpModes;

import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;

import org.firstinspires.ftc.teamcode.Bot.Alliance;
import org.firstinspires.ftc.teamcode.Bot.BotPoseStorage;
import org.firstinspires.ftc.teamcode.HardwareSubsystems.Limelight;
import org.firstinspires.ftc.teamcode.Bot.AllianceStorage;
import org.firstinspires.ftc.teamcode.Bot.BotOpMode;
import org.firstinspires.ftc.teamcode.Pedro.Poses;

import java.util.Locale;

@com.qualcomm.robotcore.eventloop.opmode.Autonomous(name="Right side; helping left side")
public class RightSideHelpingAuto extends BotOpMode {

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
        follower.setPose(Poses.rightStartingPose);

        sequential(
                followLinear(Poses.rightStartingPose, Poses.rightHive),
                shoot(),

                // Garden
                lowerArmAndCollect(),
                followCurve(Poses.gardenCollect, Poses.rightHive, Poses.controlPointToGarden, Poses.gardenCollect),
                waitMs(1000),

                parallel(
                        followLinear(Poses.gardenCollect, Poses.rightHive),
                        waitMs(500).then(raiseArmToCheckHive())
                ),
                waitUntil(() -> armHinge.isAtTargetAngle()),
                conditional(
                        () -> limelight.canSeeHiveCell(Limelight.HiveCell.BLUE_SCORING) ||
                                limelight.canSeeHiveCell(Limelight.HiveCell.RED_AUDIENCE),
                        sequential(
                                shoot(),
                                lowerArmAndStopCollecting(),
                                followLinear(Poses.rightParkSetup, Poses.rightPark)
                        ),
                        sequential(
                                lowerArmAndStopCollecting(),

                                followLinear(Poses.helpingLeftHiveSetup, Poses.helpingLeftHive),
                                followLinear(Poses.helpingLeftHive, Poses.leftHive),
                                shoot(),
                                followLinear(Poses.leftHive, Poses.helpingLeftHive),

                                lowerArmAndStopCollecting(),

                                followLinear(Poses.helpingLeftHive, Poses.rightParkSetup),
                                followLinear(Poses.rightParkSetup, Poses.rightPark)
                        )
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
}
