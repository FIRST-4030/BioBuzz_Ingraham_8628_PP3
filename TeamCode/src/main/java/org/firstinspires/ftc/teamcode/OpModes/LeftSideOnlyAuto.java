package org.firstinspires.ftc.teamcode.OpModes;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.deadline;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.Bot.AllianceStorage;
import org.firstinspires.ftc.teamcode.Hardware.Limelight;
import org.firstinspires.ftc.teamcode.Bot.BotOpMode;
import org.firstinspires.ftc.teamcode.pedro.Poses;

import java.util.Locale;

@com.qualcomm.robotcore.eventloop.opmode.Autonomous(name="Left side only")
public class LeftSideOnlyAuto extends BotOpMode {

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
        bot.follower.setPose(Poses.leftStartingPose);

        sequential(
                sequential(
                        bot.followLinear(Poses.leftStartingPose, Poses.leftHive),
                        raiseArmToCheckHive(),
                        waitUntilSeesLeftHive(),
                        waitMs(500),
                        shoot(),

                        lowerArmAndStopCollecting(),
                        bot.followLinear(Poses.leftHive, Poses.leftCorner),

                        waitUntil(() -> false) // Just sit and wait
                ).until(() -> getRuntime() > 25),
                parallel(
                        bot.followLinear(Poses.leftCorner, Poses.leftPark),
                        waitMs(200).then(lowerArmAndStopCollecting())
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
        bot.telemetry.addData("heading", bot.follower.pose().heading());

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

    // --- Ivy ---

    Command waitUntilSeesLeftHive() {
        return waitUntil(() ->
            bot.limelight.canSeeHiveCell(Limelight.HiveCell.BLUE_AUDIENCE) ||
                    bot.limelight.canSeeHiveCell(Limelight.HiveCell.RED_SCORING)
        );
    }

    Command shoot() {
        return deadline(waitMs(3000), infiniteAimAndShoot());
    }

    Command lowerArmAndStopCollecting() {
        return instant(() -> {
            bot.armHinge.moveToCollectingPosition();
            bot.shooter.stop();
            bot.flipper.stop();
            bot.gate.close();
        }).requiring(bot.armHinge, bot.shooter, bot.flipper, bot.gate);
    }

    Command raiseArmToCheckHive() {
        return instant(() -> {
            bot.armHinge.lookAtHive();
            bot.shooter.stop();
            bot.flipper.stop();
            bot.gate.close();
            bot.limelight.switchToAllianceHivePipeline();
        }).requiring(bot.armHinge, bot.shooter, bot.flipper, bot.gate);
    }

    Command raiseArmAndTakeAim() {
        return instant(() -> {
            bot.armHinge.lookAtHive();
            bot.shooter.doGeneralShootRPM();
            bot.flipper.stop();
            bot.gate.close();
            bot.limelight.switchToAllianceHivePipeline();
        }).requiring(bot.armHinge, bot.shooter, bot.flipper, bot.gate);
    }

    Command infiniteAimAndShoot() {
        return sequential(
                raiseArmAndTakeAim(),
                infinite(() -> {
                    bot.lockOntoHiveWhileStill();
                    bot.limelight.switchToExactHivePipeline();
                    bot.shooter.doDistanceSpecificShootRPM();
                    if (bot.isReadyToShoot()) {
                        bot.gate.open();
                        bot.flipper.doShootRPM();
                    } else {
                        bot.gate.close();
                        bot.flipper.stop();
                    }
                })
        ).requiring(bot.follower, bot.armHinge, bot.shooter, bot.flipper, bot.gate);
    }
}
