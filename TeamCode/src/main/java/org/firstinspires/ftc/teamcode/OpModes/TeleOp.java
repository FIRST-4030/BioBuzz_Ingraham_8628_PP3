package org.firstinspires.ftc.teamcode.OpModes;

import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.Bot.AllianceStorage;
import org.firstinspires.ftc.teamcode.Bot.BotposeStorage;
import org.firstinspires.ftc.teamcode.Hardware.Limelight;
import org.firstinspires.ftc.teamcode.Bot.BotOpMode;
import org.firstinspires.ftc.teamcode.pedro.Poses;

import java.util.Locale;

@com.qualcomm.robotcore.eventloop.opmode.TeleOp(name="TeleOp")
public class TeleOp extends BotOpMode {

    boolean aiming = false;

    @Override
    public void init() {
        super.init();
    }

    @Override
    public void init_loop() {
        bot.controlHub.processBotIdentificationTelemetry(bot.telemetry);
        AllianceStorage.initLoopProcess(bot.telemetry, gamepad1);

        bot.telemetry.addLine();
        bot.telemetry.addData("Follower x", BotposeStorage.botpose.x());
        bot.telemetry.addData("Follower y", BotposeStorage.botpose.y());
        telemetry.addLine( "^^^ RB + Y: Reset to bottom-left corner ^^^");

        if (gamepad1.right_bumper && gamepad1.yWasPressed()) {
            bot.follower.setPose(Poses.rightCorner);
        }

        super.init_loop();
    }

    @Override
    public void start() {
        super.start();
        bot.lowerArmAndStopCollecting().schedule();
    }

    @Override
    public void loop() {
        if (aiming && bot.limelight.resultHasGoodTargets()) {
            bot.lockedOntoHiveArcadeDrive(gamepad1);
        } else {
            bot.arcadeDrive(gamepad1);
        }

        if (gamepad1.rightBumperWasPressed()) bot.lowerArmAndCollect().schedule();
        if (gamepad1.rightTriggerWasPressed()) bot.infiniteAimAndShoot().schedule();
        if (gamepad1.leftBumperWasPressed()) bot.lowerArmAndStopCollecting().schedule();
        if (gamepad1.leftTriggerWasPressed()) ejectSequence().schedule();

        if (gamepad1.startWasPressed()) bot.raiseArmAndTakeAim().schedule();

        if (gamepad1.dpadDownWasPressed()) resetPoseToRightCorner().schedule();
        if (gamepad1.dpadUpWasPressed()) resetPoseToLeftCorner().schedule();

        super.loop();
        handleTelemetry();
    }

    public void handleTelemetry() {
        bot.telemetry.addLine("LB: Idle, RB: Collect, RT: Aim + Shoot, LT: Eject");
        if (!(AllianceStorage.getAlliance() == AllianceStorage.Alliance.RED || AllianceStorage.getAlliance() == AllianceStorage.Alliance.BLUE)) {
            bot.telemetry.addLine("WARNING: ALLIANCE UNSET! You should re-init!");
        } else {
            bot.telemetry.addData("Alliance", AllianceStorage.getAlliance());
        }

        bot.telemetry.addData("Can see red audience", bot.limelight.canSeeHiveCell(Limelight.HiveCell.RED_AUDIENCE));
        bot.telemetry.addData("Can see blue audience", bot.limelight.canSeeHiveCell(Limelight.HiveCell.BLUE_AUDIENCE));
        bot.telemetry.addData("Can see red scoring", bot.limelight.canSeeHiveCell(Limelight.HiveCell.RED_SCORING));
        bot.telemetry.addData("Can see blue scoring", bot.limelight.canSeeHiveCell(Limelight.HiveCell.BLUE_SCORING));
        bot.telemetry.addData("Distance to hive (CM)", bot.limelight.getDistanceCMFromHive());

        bot.telemetry.addLine("-------");
        bot.telemetry.addData("Follower x", BotposeStorage.botpose.x());
        bot.telemetry.addData("Follower y", BotposeStorage.botpose.y());
        bot.telemetry.addData("Follower heading", bot.follower.pose().heading());
        bot.telemetry.addData("Near garden side", BotposeStorage.botpose.y() < 70.5);
        bot.telemetry.addLine();
        bot.telemetry.addData("Current arm angle (degrees)", bot.armHinge.getArmAngleDegrees());
        bot.telemetry.addData("Target arm angle (degrees)", bot.armHinge.getClippedTargetAngleDegrees());
        bot.telemetry.addData("Arm angle error", bot.armHinge.getErrorDegrees());

        bot.telemetry.addLine(String.format(Locale.US, "Shooter Shot target %.0f ,Current %.0f RPM",
                bot.shooter.getTargetRPM(), bot.shooter.getRPM()));
        bot.telemetry.addData("Shooter at speed?", bot.shooter.atSpeed());
        bot.telemetry.addLine(String.format(Locale.US, "Flipper Shot target %.0f ,Current %.0f RPM",
                bot.flipper.getTargetRPM(), bot.flipper.getRPM()));
        bot.telemetry.addData("Flipper at speed?", bot.flipper.atSpeed());

        bot.telemetry.addData("Ready to shoot?", bot.isReadyToShoot());

        bot.telemetry.addLine();
        if (bot.limelight.latestStatusIsValid()) {
            bot.telemetry.addData("Pipeline", bot.limelight.getCurrentPipelineName());
        } else {
            bot.telemetry.addLine("!!! Limelight is unresponsive! may be disconnected");
        }

        bot.telemetry.addLine();
        if (bot.limelight.resultHasGoodTargets()) {
            bot.telemetry.addData("On target", bot.limelight.isOnTarget());
        } else {
            bot.telemetry.addLine("No good targets visible");
        }

        bot.telemetry.update();
    }

    // --- Ivy ---

    Command resetPoseToLeftCorner() {
        return instant(() -> {
            bot.follower.setPose(Poses.leftCorner);
            ManualDrive.driveOrHold(bot.follower,
                    0.1, 0.1, 0.1); // Disgusting but it works
        }).requiring(bot.follower);
    }

    Command resetPoseToRightCorner() {
        return instant(() -> {
            bot.follower.setPose(Poses.rightCorner);
            ManualDrive.driveOrHold(bot.follower,
                    0.1, 0.1, 0.1);
        }).requiring(bot.follower);
    }

    Command ejectSequence() {
        return sequential(
                instant(() -> {
                    aiming = false;
                    bot.armHinge.moveToCollectingPosition();
                    bot.shooter.stop();
                    bot.flipper.stop();
                    bot.gate.close();
                }),
                waitUntil(bot.armHinge::isAtTargetAngle),
                instant(() -> {
                    bot.flipper.doEjectRPM();
                    bot.gate.open();
                })
        ).requiring(bot.armHinge, bot.shooter, bot.flipper, bot.gate);
    }
}