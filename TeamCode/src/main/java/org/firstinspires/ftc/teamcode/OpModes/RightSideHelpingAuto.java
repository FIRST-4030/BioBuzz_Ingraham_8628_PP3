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
}
