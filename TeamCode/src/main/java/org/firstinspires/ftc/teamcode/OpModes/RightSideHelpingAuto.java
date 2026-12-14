package org.firstinspires.ftc.teamcode.OpModes;

import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;

import org.firstinspires.ftc.teamcode.Hardware.Limelight;
import org.firstinspires.ftc.teamcode.Bot.AllianceStorage;
import org.firstinspires.ftc.teamcode.Bot.BotOpMode;
import org.firstinspires.ftc.teamcode.pedro.Poses;

import java.util.Locale;

@com.qualcomm.robotcore.eventloop.opmode.Autonomous(name="Right side; helping left side")
public class RightSideHelpingAuto extends BotOpMode {

    @Override
    public void init() {
        super.init();
    }

    @Override
    public void init_loop() {
        bot.controlHub.processBotIdentificationTelemetry(bot.telemetry);
        AllianceStorage.initLoopProcess(bot.telemetry, gamepad1);
        super.init_loop();
    }

    @Override
    public void start() {
        super.start();
        bot.follower.setPose(Poses.rightStartingPose);

        sequential(
                bot.followLinear(Poses.rightStartingPose, Poses.rightHive),
                bot.shoot(),

                // Garden
                bot.lowerArmAndCollect(),
                bot.followCurve(Poses.gardenCollect, Poses.rightHive, Poses.controlPointToGarden, Poses.gardenCollect),
                waitMs(1000),

                parallel(
                        bot.followLinear(Poses.gardenCollect, Poses.rightHive),
                        waitMs(500).then(bot.raiseArmToCheckHive())
                ),
                waitUntil(() -> bot.armHinge.isAtTargetAngle()),
                conditional(
                        () -> bot.limelight.canSeeHiveCell(Limelight.HiveCell.BLUE_SCORING) ||
                                bot.limelight.canSeeHiveCell(Limelight.HiveCell.RED_AUDIENCE),
                        sequential(
                                bot.shoot(),
                                bot.lowerArmAndStopCollecting(),
                                bot.followLinear(Poses.rightParkSetup, Poses.rightPark)
                        ),
                        sequential(
                                bot.lowerArmAndStopCollecting(),

                                bot.followLinear(Poses.helpingLeftHiveSetup, Poses.helpingLeftHive),
                                bot.followLinear(Poses.helpingLeftHive, Poses.leftHive),
                                bot.shoot(),
                                bot.followLinear(Poses.leftHive, Poses.helpingLeftHive),

                                bot.lowerArmAndStopCollecting(),

                                bot.followLinear(Poses.helpingLeftHive, Poses.rightParkSetup),
                                bot.followLinear(Poses.rightParkSetup, Poses.rightPark)
                        )
                )
        ).schedule();
    }

    @Override
    public void loop() {
        super.loop();
        handleTelemetry();
    }

    public void handleTelemetry() {
        if (!(AllianceStorage.getAlliance() == AllianceStorage.Alliance.RED || AllianceStorage.getAlliance() == AllianceStorage.Alliance.BLUE)) {
            bot.telemetry.addLine("WARNING: ALLIANCE UNSET! You should re-init!");
        } else {
            bot.telemetry.addData("Alliance", AllianceStorage.getAlliance());
        }

        bot.telemetry.addData("Can see red audience", bot.limelight.canSeeHiveCell(Limelight.HiveCell.RED_AUDIENCE));
        bot.telemetry.addData("Can see blue audience", bot.limelight.canSeeHiveCell(Limelight.HiveCell.BLUE_AUDIENCE));
        bot.telemetry.addData("Can see red scoring", bot.limelight.canSeeHiveCell(Limelight.HiveCell.RED_SCORING));
        bot.telemetry.addData("Can see blue scoring", bot.limelight.canSeeHiveCell(Limelight.HiveCell.BLUE_SCORING));
        bot.telemetry.addData("x", bot.follower.pose().x());
        bot.telemetry.addData("y", bot.follower.pose().y());

        bot.telemetry.addLine("-------");
        bot.telemetry.addData("Current arm angle (degrees)", bot.armHinge.getArmAngleDegrees());
        bot.telemetry.addData("Target arm angle (degrees)", bot.armHinge.getClippedTargetAngleDegrees());

        bot.telemetry.addLine(String.format(Locale.US, "Shooter Shot target %.0f ,Current %.0f RPM",
                bot.shooter.getTargetRPM(), bot.shooter.getRPM()));
        bot.telemetry.addData("Shooter at speed?", bot.shooter.atSpeed());
        bot.telemetry.addLine(String.format(Locale.US, "Flipper Shot target %.0f ,Current %.0f RPM",
                bot.flipper.getTargetRPM(), bot.flipper.getRPM()));
        bot.telemetry.addData("Flipper at speed?", bot.flipper.atSpeed());

        bot.telemetry.addData("Ready to shoot?", bot.isReadyToShoot());

        bot.telemetry.addLine();
        bot.telemetry.addData("Pipeline", bot.limelight.getCurrentPipelineName());

        bot.telemetry.addLine();
        if (bot.limelight.resultHasGoodTargets()) {
            bot.telemetry.addData("On target", bot.limelight.isOnTarget());
        } else {
            bot.telemetry.addLine("No good targets visible");
        }

        bot.telemetry.update();
    }
}
