package org.firstinspires.ftc.teamcode.Bot;

import androidx.annotation.NonNull;

import com.qualcomm.robotcore.hardware.Gamepad;
import org.firstinspires.ftc.robotcore.external.Telemetry;

public class AllianceStorage {
    private static Alliance alliance = Alliance.UNKNOWN;

    @NonNull
    public static Alliance getAlliance() {
        if (alliance == null) return Alliance.UNKNOWN;
        return alliance;
    }

    public static void setAlliance(Alliance alliance) {
        AllianceStorage.alliance = alliance;
    }

    /**
     * Prints information about Blackboard values and lets the user adjust them manually if need be.
     * @param telemetry The telemetry instance to print to.
     * @param gamepad The gamepad that should be used to adjust values.
     */
    public static void initLoopProcess(Telemetry telemetry, Gamepad gamepad) {
        telemetry.addLine("--- BLACKBOARD ---");
        telemetry.addData("Alliance", AllianceStorage.getAlliance());
        telemetry.addLine("^^^ RB + X: Blue,  RB + B: Red ^^^");
        telemetry.addLine();

        if (gamepad.right_bumper) {
            if (gamepad.xWasPressed()) {
                AllianceStorage.setAlliance(Alliance.BLUE);
            } else if (gamepad.bWasPressed()) {
                AllianceStorage.setAlliance(Alliance.RED);
            }
        }
    }

    public static void processTelemetry(Telemetry telemetry) {
        telemetry.addLine();
//        telemetry.addLine("--- Alliance ---");
        if (!(AllianceStorage.getAlliance() == Alliance.RED || AllianceStorage.getAlliance() == Alliance.BLUE)) {
            telemetry.addLine("WARNING: ALLIANCE UNSET! You should re-init!");
        } else {
            telemetry.addData("Alliance", AllianceStorage.getAlliance());
        }
    }
}
