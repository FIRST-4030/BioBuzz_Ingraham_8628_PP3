package org.firstinspires.ftc.teamcode.HardwareSubsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class DoubleMotorFlywheel {
    DcMotorEx leftMotor;
    DcMotorEx rightMotor;

    // This class is mostly reworked from 8628's DECODE season "Shooter" class, and is intended as
    // a general-purpose flywheel motor controller for both our flipper and shooter flywheels.

    // These values should be tuned per-flywheel ideally; but just defaults to the values from DECODE
    public double Kp = 0.3; // Set Kp to zero when tuning the KVelocity term!!
    public double KVelocity = 0.0243; // power multiplier for rotations per second
    private double ticksPerRevolution = 28 ;  // REV HD Hex 1:1 Motor Encoder
    private double rpmTolerance = 50;
    private boolean holdZeroRPM = true;

    private double targetRPM = 0;

    public DoubleMotorFlywheel(HardwareMap hardwareMap, String leftName, String rightName, DcMotorSimple.Direction dir1, DcMotorSimple.Direction dir2) {
        leftMotor = (DcMotorEx) hardwareMap.get(DcMotor.class, leftName);
        leftMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        leftMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);  // WITH OUT!
        leftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        leftMotor.setDirection(dir1);

        rightMotor = (DcMotorEx) hardwareMap.get(DcMotor.class, rightName);
        rightMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        rightMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);  // WITH OUT!
        rightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        rightMotor.setDirection(dir2);
    }

    // Important to use!
    public void setControllerValues(double Kp, double KVelocity, double ticksPerRevolution, double rpmTolerance, boolean holdZeroRPM) {
        this.Kp = Kp;
        this.KVelocity = KVelocity;
        this.ticksPerRevolution = ticksPerRevolution;
        this.rpmTolerance = rpmTolerance;
        this.holdZeroRPM = holdZeroRPM;
    }

    public void updatePower() {
        if (targetRPM == 0 && !holdZeroRPM) {
            leftMotor.setPower(0);
            rightMotor.setPower(0);
            return;
        }

        double currentVelocity = this.getRPM();
        double rpmError = targetRPM - currentVelocity;
        double setPower = targetRPM * KVelocity + rpmError * Kp;
        leftMotor.setPower(setPower);
        rightMotor.setPower(setPower);
    }

    public void stop() {
        targetRPM = 0;
        leftMotor.setPower(0);
        rightMotor.setPower(0);
    }

    public void setTargetRPM(double velocity) {
        this.targetRPM = velocity;
    }

    public double getTargetRPM() {
        return this.targetRPM;
    }

    public double getTicks() {
        return leftMotor.getCurrentPosition();
    }

    public double getPower() {
        return leftMotor.getPower();
    }

    public double getRPM() {
        return (leftMotor.getVelocity() / ticksPerRevolution) * 60;
    }

    public boolean atSpeed() {
        double currentVelocity = this.getRPM();
        double rpmError = targetRPM - currentVelocity;

        return Math.abs(rpmError) < rpmTolerance;
    }
}
