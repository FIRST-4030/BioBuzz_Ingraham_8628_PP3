package org.firstinspires.ftc.teamcode.OpModes;

import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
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
        handleTelemetry();
    }

    public void handleTelemetry() {
        if (!(AllianceStorage.getAlliance() == AllianceStorage.Alliance.RED || AllianceStorage.getAlliance() == AllianceStorage.Alliance.BLUE)) {
            telemetry.addLine("WARNING: ALLIANCE UNSET! You should re-init!");
        } else {
            telemetry.addData("Alliance", AllianceStorage.getAlliance());
        }

        telemetry.addData("Can see red audience", limelight.canSeeHiveCell(Limelight.HiveCell.RED_AUDIENCE));
        telemetry.addData("Can see blue audience", limelight.canSeeHiveCell(Limelight.HiveCell.BLUE_AUDIENCE));
        telemetry.addData("Can see red scoring", limelight.canSeeHiveCell(Limelight.HiveCell.RED_SCORING));
        telemetry.addData("Can see blue scoring", limelight.canSeeHiveCell(Limelight.HiveCell.BLUE_SCORING));
        telemetry.addData("x", follower.pose().x());
        telemetry.addData("y", follower.pose().y());
        telemetry.addData("heading", follower.pose().heading());

        telemetry.addLine("-------");
        telemetry.addData("Current arm angle (degrees)", armHinge.getArmAngleDegrees());
        telemetry.addData("Target arm angle (degrees)", armHinge.getClippedTargetAngleDegrees());

        telemetry.addLine(String.format(Locale.US, "Shooter Shot target %.0f ,Current %.0f RPM",
                shooter.getTargetRPM(), shooter.getRPM()));
        telemetry.addData("Shooter at speed?", shooter.atSpeed());
        telemetry.addLine(String.format(Locale.US, "Flipper Shot target %.0f ,Current %.0f RPM",
                flipper.getTargetRPM(), flipper.getRPM()));
        telemetry.addData("Flipper at speed?", flipper.atSpeed());

        telemetry.addData("Ready to shoot?", isReadyToShoot());

        telemetry.addLine();
        telemetry.addData("Pipeline", limelight.getCurrentPipelineName());

        telemetry.addLine();
        if (limelight.resultHasGoodTargets()) {
            telemetry.addData("On target", limelight.isOnTarget());
        } else {
            telemetry.addLine("No good targets visible");
        }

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
