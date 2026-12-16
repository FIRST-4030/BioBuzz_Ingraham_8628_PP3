package org.firstinspires.ftc.teamcode.HardwareSubsystems;

import static com.pedropathing.ivy.commands.Commands.infinite;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.generalUtilities.RunningAverageArray;
import org.firstinspires.ftc.robotcore.external.Telemetry;

public class ArmHinge {

    private final DcMotor motor;
    private final AnalogInput armPotentiometer;
    private final Limelight limelight;

    // 90 degrees is defined as parallel to the ground.
    public static final double MIN_ANGLE_DEG = 55.0;
    public static final double MAX_ANGLE_DEG = 125.0;  // TODO: Check angle at 29" arm height again

    public static final double COLLECTING_ARM_ANGLE_DEG = 50.0;
    public static final double AIMING_ARM_ANGLE_DEG = 110.0;
    public static final double FLOWER_ARM_ANGLE_DEG = 125.0;

    public static final double ANGLE_TOLERANCE = 10;

    private static final double kP = 0.04;
    private static final double kG = 0.32;
    private static final double kSpring = -0.15;

    private double targetAngle = MIN_ANGLE_DEG;
    private final RunningAverageArray targetAngleRunningAverage = new RunningAverageArray(10, true);
    private boolean lookingForHive = false;

    public ArmHinge(HardwareMap hardwareMap, Limelight limelight) {
        motor = hardwareMap.get(DcMotor.class, "arm");
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        armPotentiometer = hardwareMap.get(AnalogInput.class, "arm_potentiometer");
        this.limelight = limelight;
    }

    public void update() {
        if (!isPotentiometerConnected()) {
            stop();
            return;
        }

        if (lookingForHive) {
            setTargetAngleDegrees(calculateHiveFollowingTargetAngle());
        }

        driveArmToTargetAngle();
    }

    public void moveToCollectingPosition() {
        lookingForHive = false;
        targetAngle = COLLECTING_ARM_ANGLE_DEG;
    }

    public void moveToFlowerPosition() {
        lookingForHive = false;
        targetAngle = FLOWER_ARM_ANGLE_DEG;
    }

    public void lookAtHive() {
        lookingForHive = true;
    }

    private double getClippedTargetAngleDegrees() {
        return Range.clip(this.targetAngle, MIN_ANGLE_DEG, MAX_ANGLE_DEG);
    }

    private void driveArmToTargetAngle() { // TODO: Test that the running average works!!
        double currentArmAngleDegrees = this.getArmAngleDegrees();
        targetAngleRunningAverage.add(targetAngle);

        double power = calculateHingePowerForAngle(currentArmAngleDegrees, targetAngleRunningAverage.getAverage());

        motor.setPower(power);
    }

    public void stop() {
        motor.setPower(0);
    }

    private double calculateHingePowerForAngle(double currentArmAngleDegrees, double goalArmAngleDegrees) {
        double clippedGoalArmAngleDegrees = Range.clip(goalArmAngleDegrees, MIN_ANGLE_DEG, MAX_ANGLE_DEG);

        double error = clippedGoalArmAngleDegrees - currentArmAngleDegrees;

        // Angle is relative to ground (90° = horizontal)
        double feedForwardGravity = kG * Math.cos(Math.toRadians(currentArmAngleDegrees - 90));
        double feedForwardSpring = Math.abs(180 - currentArmAngleDegrees) * kSpring;
        double power = (error * kP) + feedForwardGravity + feedForwardSpring;
        return Range.clip(power, -1.0, 1.0);
    }

    private double calculateHiveFollowingTargetAngle() {
        double currentArmAngleDegrees = getArmAngleDegrees();
        double targetAngleDegrees = AIMING_ARM_ANGLE_DEG;

        if (limelight != null && limelight.resultHasGoodTargets() && getArmAngleDegrees() > 90) { // TODO: > 100°? Is this okay?
            double angleOffset = limelight.getYError();
            targetAngleDegrees = currentArmAngleDegrees + angleOffset;
        }

        return targetAngleDegrees;
    }

    public double getArmAngleDegrees() {
        return 109.11623 * getPotentiometerVoltage() + 40.01092;
    }

    public boolean isLookingForHive() {
        return lookingForHive;
    }

    private void setTargetAngleDegrees(double targetAngle) {
        this.targetAngle = targetAngle;
    }

    public double getErrorDegrees() {
        double clippedGoalArmAngleDegrees = Range.clip(targetAngle, MIN_ANGLE_DEG, MAX_ANGLE_DEG);
        return clippedGoalArmAngleDegrees - getArmAngleDegrees();
    }

    public boolean isAtTargetAngle() {
        return Math.abs(getErrorDegrees()) < ANGLE_TOLERANCE;
    }

    public boolean isPotentiometerConnected() {
        double v = getPotentiometerVoltage();
        return v > 0.05 && v < 3.25;
    }

    public double getPotentiometerVoltage() {
        return armPotentiometer.getVoltage();
    }

    public void processTelemetry(Telemetry telemetry) {
        telemetry.addLine();
//        telemetry.addLine("--- Arm Hinge ---");
        telemetry.addData("Current arm angle (degrees)", this.getArmAngleDegrees());
        telemetry.addData("Target arm angle (degrees)", this.getClippedTargetAngleDegrees());
        telemetry.addData("Arm angle error", this.getErrorDegrees());
    }

    // --- Ivy ---

    public Command periodic() {
        return infinite(this::update);
    }
}
