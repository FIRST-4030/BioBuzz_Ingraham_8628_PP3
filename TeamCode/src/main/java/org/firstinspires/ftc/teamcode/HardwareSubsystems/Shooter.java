package org.firstinspires.ftc.teamcode.HardwareSubsystems;

import static com.pedropathing.ivy.commands.Commands.infinite;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.generalUtilities.RunningAverageArray;

public class Shooter {

    public DoubleMotorFlywheel flywheel;
    private final Limelight limelight;
    private final RunningAverageArray distanceRunningAverage;

    public static final double COLLECT_RPM = -1500;
    public static final double GENERAL_SHOOT_RPM = 2500;

    public static final double MAX_RPM = 2700;

    public Shooter(HardwareMap hardwareMap, Limelight limelight) {
        this.limelight = limelight;

        flywheel = new DoubleMotorFlywheel(hardwareMap,
                "left_shooter",
                "right_shooter",
                DcMotorSimple.Direction.FORWARD,
                DcMotorSimple.Direction.REVERSE);
        flywheel.setControllerValues(0.002, 0.000213, 28, 100.0, false);

        distanceRunningAverage = new RunningAverageArray(8, true);
    }

    public void doCollectRPM() {
        flywheel.setTargetRPM(COLLECT_RPM);
    }

    public void doGeneralShootRPM() {
        flywheel.setTargetRPM(GENERAL_SHOOT_RPM);
    }

    public void doDistanceSpecificShootRPM() {
        double calculatedRPM = 2600;
        if (distanceRunningAverage.getAverage() > 0) {
            calculatedRPM = (distanceRunningAverage.getAverage() * 6.5217) + 1732.6087;
        }

        double clippedRPM = Range.clip(calculatedRPM, -MAX_RPM, MAX_RPM);

        flywheel.setTargetRPM(clippedRPM);
    }

    public void stop() {
        flywheel.stop();
    }

    public boolean atSpeed() {
        return flywheel.atSpeed();
    }

    public double getRPM() {
        return flywheel.getRPM();
    }

    public double getTargetRPM() {
        return flywheel.getTargetRPM(); // TODO: Encoders aren't sending any values
    }

    // --- Ivy ---

    public Command periodic() {
        return infinite(() -> {
            distanceRunningAverage.add(limelight.getDistanceCMFromHive());
            flywheel.updatePower();
        });
    }
}
