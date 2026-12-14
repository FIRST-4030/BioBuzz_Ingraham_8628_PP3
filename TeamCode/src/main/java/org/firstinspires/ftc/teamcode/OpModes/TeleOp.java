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
        controlHub.processBotIdentificationTelemetry(telemetry);
        AllianceStorage.initLoopProcess(telemetry, gamepad1);

        telemetry.addLine();
        telemetry.addData("Follower x", BotposeStorage.botpose.x());
        telemetry.addData("Follower y", BotposeStorage.botpose.y());
        telemetry.addLine( "^^^ RB + Y: Reset to bottom-left corner ^^^");

        if (gamepad1.right_bumper && gamepad1.yWasPressed()) {
            follower.setPose(Poses.rightCorner);
        }

        super.init_loop();
    }

    @Override
    public void start() {
        super.start();
        lowerArmAndStopCollecting().schedule();
    }

    @Override
    public void loop() {
        if (aiming && limelight.resultHasGoodTargets()) {
            lockedOntoHiveArcadeDrive(gamepad1);
        } else {
            arcadeDrive(gamepad1);
        }

        if (gamepad1.rightBumperWasPressed()) lowerArmAndCollect().schedule();
        if (gamepad1.rightTriggerWasPressed()) infiniteAimAndShoot().schedule();
        if (gamepad1.leftBumperWasPressed()) lowerArmAndStopCollecting().schedule();
        if (gamepad1.leftTriggerWasPressed()) ejectSequence().schedule();

        if (gamepad1.startWasPressed()) raiseArmAndTakeAim().schedule();

        if (gamepad1.dpadDownWasPressed()) resetPoseToRightCorner().schedule();
        if (gamepad1.dpadUpWasPressed()) resetPoseToLeftCorner().schedule();

        super.loop();
        handleTelemetry();
    }

    public void handleTelemetry() {
        telemetry.addLine("LB: Idle, RB: Collect, RT: Aim + Shoot, LT: Eject");
        if (!(AllianceStorage.getAlliance() == AllianceStorage.Alliance.RED || AllianceStorage.getAlliance() == AllianceStorage.Alliance.BLUE)) {
            telemetry.addLine("WARNING: ALLIANCE UNSET! You should re-init!");
        } else {
            telemetry.addData("Alliance", AllianceStorage.getAlliance());
        }

        telemetry.addData("Can see red audience", limelight.canSeeHiveCell(Limelight.HiveCell.RED_AUDIENCE));
        telemetry.addData("Can see blue audience", limelight.canSeeHiveCell(Limelight.HiveCell.BLUE_AUDIENCE));
        telemetry.addData("Can see red scoring", limelight.canSeeHiveCell(Limelight.HiveCell.RED_SCORING));
        telemetry.addData("Can see blue scoring", limelight.canSeeHiveCell(Limelight.HiveCell.BLUE_SCORING));
        telemetry.addData("Distance to hive (CM)", limelight.getDistanceCMFromHive());

        telemetry.addLine("-------");
        telemetry.addData("Follower x", BotposeStorage.botpose.x());
        telemetry.addData("Follower y", BotposeStorage.botpose.y());
        telemetry.addData("Follower heading", follower.pose().heading());
        telemetry.addData("Near garden side", BotposeStorage.botpose.y() < 70.5);
        telemetry.addLine();
        telemetry.addData("Current arm angle (degrees)", armHinge.getArmAngleDegrees());
        telemetry.addData("Target arm angle (degrees)", armHinge.getClippedTargetAngleDegrees());
        telemetry.addData("Arm angle error", armHinge.getErrorDegrees());

        telemetry.addLine(String.format(Locale.US, "Shooter Shot target %.0f ,Current %.0f RPM",
                shooter.getTargetRPM(), shooter.getRPM()));
        telemetry.addData("Shooter at speed?", shooter.atSpeed());
        telemetry.addLine(String.format(Locale.US, "Flipper Shot target %.0f ,Current %.0f RPM",
                flipper.getTargetRPM(), flipper.getRPM()));
        telemetry.addData("Flipper at speed?", flipper.atSpeed());

        telemetry.addData("Ready to shoot?", isReadyToShoot());

        telemetry.addLine();
        if (limelight.latestStatusIsValid()) {
            telemetry.addData("Pipeline", limelight.getCurrentPipelineName());
        } else {
            telemetry.addLine("!!! Limelight is unresponsive! may be disconnected");
        }

        telemetry.addLine();
        if (limelight.resultHasGoodTargets()) {
            telemetry.addData("On target", limelight.isOnTarget());
        } else {
            telemetry.addLine("No good targets visible");
        }

        telemetry.update();
    }

    // --- Ivy ---

    Command resetPoseToLeftCorner() {
        return instant(() -> {
            follower.setPose(Poses.leftCorner);
            ManualDrive.driveOrHold(follower,
                    0.1, 0.1, 0.1); // Disgusting but it works
        }).requiring(follower);
    }

    Command resetPoseToRightCorner() {
        return instant(() -> {
            follower.setPose(Poses.rightCorner);
            ManualDrive.driveOrHold(follower,
                    0.1, 0.1, 0.1);
        }).requiring(follower);
    }

    Command ejectSequence() {
        return sequential(
                instant(() -> {
                    aiming = false;
                    armHinge.moveToCollectingPosition();
                    shooter.stop();
                    flipper.stop();
                    gate.close();
                }),
                waitUntil(armHinge::isAtTargetAngle),
                instant(() -> {
                    flipper.doEjectRPM();
                    gate.open();
                })
        ).requiring(armHinge, shooter, flipper, gate);
    }
}