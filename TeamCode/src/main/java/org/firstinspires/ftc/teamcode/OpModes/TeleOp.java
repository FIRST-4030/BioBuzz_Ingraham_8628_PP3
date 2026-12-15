package org.firstinspires.ftc.teamcode.OpModes;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.Bot.Alliance;
import org.firstinspires.ftc.teamcode.Bot.AllianceStorage;
import org.firstinspires.ftc.teamcode.Bot.BotPoseStorage;
import org.firstinspires.ftc.teamcode.HardwareSubsystems.Limelight;
import org.firstinspires.ftc.teamcode.Bot.BotOpMode;
import org.firstinspires.ftc.teamcode.Pedro.Poses;

import java.util.Locale;

@com.qualcomm.robotcore.eventloop.opmode.TeleOp(name="TeleOp")
public class TeleOp extends BotOpMode {

    @Override
    public void init() {
        super.init();
    }

    @Override
    public void init_loop() {
        controlHub.processBotIdentificationTelemetry(telemetry);
        AllianceStorage.initLoopProcess(telemetry, gamepad1);

        telemetry.addLine();
        telemetry.addData("Follower x", BotPoseStorage.botPose.x());
        telemetry.addData("Follower y", BotPoseStorage.botPose.y());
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
        if (armHinge.isLookingForHive() && limelight.resultHasGoodTargets()) {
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
    }

    @Override
    public void processTelemetry() {
        telemetry.addLine("LB: Idle, RB: Collect, RT: Aim + Shoot, LT: Eject");

        AllianceStorage.processTelemetry(telemetry);
        limelight.processTelemetry(telemetry);
        BotPoseStorage.processTelemetry(telemetry);
        armHinge.processTelemetry(telemetry);
        processShootingTelemetry(telemetry);
        limelight.processTelemetry(telemetry);

        telemetry.update();
    }

    // --- Ivy ---

    Command resetPoseToLeftCorner() {
        return instant(() -> {
            follower.setPose(Poses.leftCorner);
            ManualDrive.driveOrHold(follower,
                    0.1, 0, 0); // Disgusting but it works
        }).requiring(follower);
    }

    Command resetPoseToRightCorner() {
        return instant(() -> {
            follower.setPose(Poses.rightCorner);
            ManualDrive.driveOrHold(follower,
                    0.1, 0, 0); // Disgusting but it works
        }).requiring(follower);
    }

    Command ejectSequence() {
        return sequential(
                lowerArmAndStopCollecting(),
                waitUntil(armHinge::isAtTargetAngle),
                instant(() -> {
                    flipper.doEjectRPM();
                    gate.open();
                })
        ).requiring(armHinge, shooter, flipper, gate);
    }
}