package org.firstinspires.ftc.teamcode.Hardware;

import static com.pedropathing.ivy.commands.Commands.infinite;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

public class Shooter {

    public DoubleMotorFlywheel flywheel;

    public static final double COLLECT_RPM = -1500;
    public static double GENERAL_SHOOT_RPM = 2500;

    public static final double MAX_RPM = 2700;

    public Shooter(HardwareMap hardwareMap) {
        flywheel = new DoubleMotorFlywheel(hardwareMap, "shooter", "shooter_2", DcMotorSimple.Direction.REVERSE, DcMotorSimple.Direction.FORWARD);
        flywheel.setControllerValues(0.002, 0.000213, 28, 100.0, false);
    }

    public void doCollectRPM() {
        flywheel.setTargetRPM(COLLECT_RPM);
    }

    public void doGeneralShootRPM() {
        flywheel.setTargetRPM(GENERAL_SHOOT_RPM);
    }

    // y=6.52174x+1732.6087
    public void doDistanceSpecificShootRPM() {
        double calculatedRPM = 2500;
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
        return flywheel.getTargetRPM();
    }

    // --- Ivy ---

    public Command periodic() {
        return infinite(() -> {
            flywheel.updatePower();
        });
    }
}
