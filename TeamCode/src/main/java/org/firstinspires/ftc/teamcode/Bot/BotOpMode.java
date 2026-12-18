package org.firstinspires.ftc.teamcode.Bot;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.lazy;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.deadline;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.ivy.behaviors.InterruptedBehavior;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.curves.Curve;
import com.pedropathing.paths.curves.bezier.BezierCurve;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.generalUtilities.RunningAverageArray;
import org.firstinspires.ftc.teamcode.HardwareSubsystems.ArmHinge;
import org.firstinspires.ftc.teamcode.HardwareSubsystems.ControlHub;
import org.firstinspires.ftc.teamcode.HardwareSubsystems.Flipper;
import org.firstinspires.ftc.teamcode.HardwareSubsystems.Gate;
import org.firstinspires.ftc.teamcode.HardwareSubsystems.Limelight;
import org.firstinspires.ftc.teamcode.HardwareSubsystems.Shooter;
import org.firstinspires.ftc.teamcode.Pedro.Poses;

import java.util.Locale;

public abstract class BotOpMode extends OpMode {
    public ControlHub controlHub;
    public IMU imu;
    public Limelight limelight;
    public Follower follower;

    public Shooter shooter;
    public Flipper flipper;
    public Gate gate;
    public ArmHinge armHinge;

    private final RunningAverageArray readyToShootBooleanAverage = new RunningAverageArray(5, true);

    @Override
    public void init() {
        controlHub = new ControlHub(hardwareMap);
        imu = hardwareMap.get(IMU.class, "imu");
        limelight = new Limelight(hardwareMap);
        follower = controlHub.createBotSpecificFollower();

        shooter = new Shooter(hardwareMap, limelight);
        flipper = new Flipper(hardwareMap);
        gate = new Gate(hardwareMap);
        armHinge = new ArmHinge(hardwareMap, limelight);

        Scheduler.reset();

        schedule(
                limelight.periodic(),
                armHinge.periodic(),
                flipper.periodic(),
                shooter.periodic(),
                infinite(follower::update),
                infinite(this::updateRunningAverages),
                infinite(this::updateBotPoseStorage)
        );

        lowerArmAndStopCollecting().schedule();
    }

    @Override
    public void init_loop() {
        Scheduler.execute();

        controlHub.processBotIdentificationTelemetry(telemetry);
        AllianceStorage.initLoopProcess(telemetry, gamepad1);

        telemetry.update();
    }

    @Override
    public void start() {
        resetRuntime();
    }

    @Override
    public void loop() {
        Scheduler.execute();
        processTelemetry();
        telemetry.update();
    }

    public abstract void processTelemetry();

    public Boolean isReadyToShoot() {
        return readyToShootBooleanAverage.getAverage() > 0.5;
    }

    public void lockOntoHiveWhileStill() {
        if (limelight.resultHasGoodTargets()) {
            ManualDrive.driveOrHold(follower,
                    0, 0, limelight.getXError() * -0.03);
        } else {
            ManualDrive.driveOrHold(follower, 0, 0, 0);
        }
    }

    public void lockOntoHiveAndGamepadDrive(Gamepad gamepad) {
        if (limelight.resultHasGoodTargets()) {
            ManualDrive.driveOrHold(follower,
                    -gamepad.left_stick_y, -gamepad.left_stick_x, limelight.getXError() * -0.03 + gamepad.left_stick_x * 0.3);
        } else{
            ManualDrive.driveOrHold(follower,
                    -gamepad.left_stick_y, -gamepad.left_stick_x, -gamepad.right_stick_x);
        }
    }

    public void updateRunningAverages() {
        boolean readyToShoot = armHinge.isLookingForHive() &&
                limelight.isOnTarget() &&
                shooter.atSpeed();

        if (readyToShoot) {
            readyToShootBooleanAverage.add(1.0);
        } else {
            readyToShootBooleanAverage.add(0.0);
        }
    }

    public void updateBotPoseStorage() {
        BotPoseStorage.botPose = follower.pose();
    }

    public void processShootingTelemetry() {
        telemetry.addLine();
        telemetry.addLine(String.format(Locale.US, "Shooter Shot target %.0f ,Current %.0f RPM",
                shooter.getTargetRPM(), shooter.getRPM()));
        telemetry.addData("Shooter at speed?", shooter.atSpeed());
        telemetry.addLine(String.format(Locale.US, "Flipper target %.0f ,Current %.0f RPM",
                flipper.getTargetRPM(), flipper.getRPM()));
        telemetry.addData("Flipper at speed?", flipper.atSpeed());
        telemetry.addData("Ready to shoot?", isReadyToShoot());
    }

    // ----- Commands -----

    // --- Collecting and ejecting ---

    public Command lowerArmAndCollect() {
        return instant(() -> {
            armHinge.moveToCollectingPosition();
            shooter.stop();
            flipper.doCollectRPM();
            gate.close();
        }).requiring(armHinge, shooter, flipper, gate);
    }

    public Command lowerArmAndStopCollecting() {
        return instant(() -> {
            armHinge.moveToCollectingPosition();
            shooter.stop();
            flipper.stop();
            gate.close();
        }).requiring(armHinge, shooter, flipper, gate);
    }

    public Command lowerArmThenEject() {
        return sequential(
                lowerArmAndStopCollecting(),
                waitUntil(armHinge::isAtTargetAngle),
                instant(() -> {
                    flipper.doEjectRPM();
                    gate.open();
                })
        ).requiring(armHinge, shooter, flipper, gate);
    }

    // --- Shooting ---

    public Command raiseArmToCheckHive() {
        return instant(() -> {
            armHinge.lookAtHive();
            shooter.stop();
            flipper.stop();
            gate.close();
            limelight.requestAllianceAllHivesPipeline();
        }).requiring(armHinge, shooter, flipper, gate);
    }

    public Command raiseArmAndTakeAim() {
        return instant(() -> {
            armHinge.lookAtHive();
            shooter.doGeneralShootRPM();
            flipper.stop();
            gate.close();
            limelight.requestAllianceAllHivesPipeline();
        }).requiring(armHinge, shooter, flipper, gate);
    }

    public Command infiniteAimAndShoot() {
        return sequential(
                raiseArmAndTakeAim(),
                infinite(() -> {
                    limelight.requestPreciseHivePipeline();
                    shooter.doDistanceSpecificShootRPM();
                    if (isReadyToShoot()) {
                        gate.open();
                        flipper.doShootRPM();
                    } else {
                        gate.close();
                        flipper.stop();
                    }

                    lockOntoHiveWhileStill();
                })
        ).requiring(follower, armHinge, shooter, flipper, gate);
    }

    public Command infiniteAimAndShootWithGamepad(Gamepad gamepad) {
        return sequential(
                raiseArmAndTakeAim(),
                infinite(() -> {
                    limelight.requestPreciseHivePipeline();
                    shooter.doDistanceSpecificShootRPM();
                    if (isReadyToShoot()) {
                        gate.open();
                        flipper.doShootRPM();
                    } else {
                        gate.close();
                        flipper.stop();
                    }

                    lockOntoHiveAndGamepadDrive(gamepad);
                })
        ).requiring(follower, armHinge, shooter, flipper, gate);
    }

    public Command shoot() {
        return deadline(waitMs(3000), infiniteAimAndShoot());
    }

    // --- Driving and Pathing ---

    public Command gamepadDrive(Gamepad gamepad) {
        return infinite(() -> {
            ManualDrive.driveOrHold(follower,
                    -gamepad.left_stick_y, -gamepad.left_stick_x, -gamepad.right_stick_x);
        }).requiring(follower).setInterruptedBehavior(InterruptedBehavior.SUSPEND).setPriority(-1);
    }

    public Command followLinear(Pose pose1, Pose pose2) {
        return follow(
                follower,
                line(pose1, pose2).linear(pose1, pose2)).requiring(follower);
    }

    public Command followCurve(Pose headingPose, Pose... poses) {
        return follow(
                follower,
                Paths.path((Curve)(new BezierCurve(poses))).constant(headingPose)).requiring(follower);
    }

    public Command followConstant(Pose pose1, Pose pose2, Pose headingPose) {
        return follow(
                follower,
                line(pose1, pose2).constant(headingPose)).requiring(follower);
    }

    public Command followConstant(Pose pose1, Pose pose2, Double heading) {
        return follow(
                follower,
                line(pose1, pose2).constant(heading)).requiring(follower);
    }

    public Command lazilyDriveTo(Pose nextPose) {
        return lazy(() -> followLinear(BotPoseStorage.botPose, nextPose));
    }

    public Command resetPoseToLeftCorner() {
        return instant(() -> {
            follower.setPose(Poses.leftCorner);
            follower.stop();
        }).requiring(follower);
    }

    public Command resetPoseToRightCorner() {
        return instant(() -> {
            follower.setPose(Poses.rightCorner);
            follower.stop();
        }).requiring(follower);
    }

    // --- Misc ---

    public Command waitForever() {
        return waitUntil(() -> false);
    }
}
