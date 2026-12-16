package org.firstinspires.ftc.teamcode.HardwareSubsystems;

import static com.pedropathing.ivy.commands.Commands.infinite;

import com.pedropathing.ivy.Command;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Bot.Alliance;
import org.firstinspires.ftc.teamcode.Bot.AllianceStorage;
import org.firstinspires.ftc.teamcode.Bot.BotPoseStorage;

import java.util.ArrayList;
import java.util.List;

public class Limelight {

    public Limelight3A limelight3A;
    // Use internal results and status so we can update the data once each loop and use those
    // same results throughout the loop.
    // Be careful: changing values on the limelight won't result in a readable change until
    // the next loop at the earliest.
    private LLResult internalLatestResult;
    private LLStatus internalLatestStatus;

    public enum HiveCell {
        RED_SCORING,
        RED_AUDIENCE,
        BLUE_SCORING,
        BLUE_AUDIENCE,
        NONE,
    }

    // Pipeline ID constants
    public static final int RED_BOTH_PIPELINE = 0;
    public static final int BLUE_BOTH_PIPELINE = 1;

    public static final int RED_AUDIENCE_PIPELINE = 2;
    public static final int RED_SCORING_PIPELINE = 3;

    public static final int BLUE_SCORING_PIPELINE = 4;
    public static final int BLUE_AUDIENCE_PIPELINE = 5;

    public static final int POLLEN_PIPELINE = 6;
    public static final int ALL_HIVES_PIPELINE = 7; // TODO: Make this!!!!!!!!!!!!!!

    // Thresholds for aiming
    private static final double X_ERROR_THRESHOLD = 8;
    private static final double Y_ERROR_THRESHOLD = 8;

    // Used so that we only switch pipelines once the last requested pipeline has been successfully
    // switched to
    private int lastRequestedPipeline = -1;
    private final ElapsedTime timeSinceLastPipelineRequest = new ElapsedTime();

    public Limelight(HardwareMap hardwareMap) {
        limelight3A = hardwareMap.get(Limelight3A.class, "limelight");
        limelight3A.setPollRateHz(100); // This sets how often we ask Limelight for data (100 times per second)
        limelight3A.start(); // This tells Limelight to start looking!
    }

    public void updateData() {
        internalLatestResult = limelight3A.getLatestResult();
        internalLatestStatus = limelight3A.getStatus();

//        if (!limelightPipelineIsCurrent()) return;
        if (getCurrentPipelineID() == lastRequestedPipeline) return;
        limelight3A.pipelineSwitch(lastRequestedPipeline);
    }

    public HiveCell getHiveCellFromTagID(int tagID) {
        switch (tagID) {
            case 30:
            case 31:
            case 32:
            case 33:
                return HiveCell.RED_SCORING;
            case 34:
            case 35:
            case 36:
            case 37:
                return HiveCell.RED_AUDIENCE;
            case 38:
            case 39:
            case 40:
            case 41:
                return HiveCell.BLUE_AUDIENCE;
            case 42:
            case 43:
            case 44:
            case 45:
                return HiveCell.BLUE_SCORING;
            default:
                return HiveCell.NONE;
        }
    }

    public String getCurrentPipelineName() {
        switch (getCurrentPipelineID()) {
            case RED_BOTH_PIPELINE:
                return "RED HIVE";
            case BLUE_BOTH_PIPELINE:
                return "BLUE HIVE";
            case POLLEN_PIPELINE:
                return "POLLEN";
            case RED_AUDIENCE_PIPELINE:
                return "RED AUDIENCE";
            case RED_SCORING_PIPELINE:
                return "RED SCORING";
            case BLUE_AUDIENCE_PIPELINE:
                return "BLUE_AUDIENCE";
            case BLUE_SCORING_PIPELINE:
                return "BLUE_SCORING";
            case ALL_HIVES_PIPELINE:
                return "ALL_HIVES";
            default:
                return "Unnamed pipeline";
        }
    }

    public void switchToPollenCollectingPipeline() {
        setPipeline(POLLEN_PIPELINE);
    }

    public void switchToAllianceHivePipeline() {
        switch (AllianceStorage.getAlliance()) {
            case RED:
                setPipeline(RED_BOTH_PIPELINE);
                break;
            case BLUE:
                setPipeline(BLUE_BOTH_PIPELINE);
                break;
            default:
                setPipeline(ALL_HIVES_PIPELINE);
        }
    }

    public void switchToExactHivePipeline() {
        switch (AllianceStorage.getAlliance()) {
            case RED:
                if (BotPoseStorage.botPose.y() > 70.5) {
                    setPipeline(RED_SCORING_PIPELINE);
                } else {
                    setPipeline(RED_AUDIENCE_PIPELINE);
                }
                break;
            case BLUE:
                if (BotPoseStorage.botPose.y() > 70.5) {
                    setPipeline(BLUE_AUDIENCE_PIPELINE);
                } else {
                    setPipeline(BLUE_SCORING_PIPELINE);
                }
                break;
            default:
                setPipeline(ALL_HIVES_PIPELINE);
        }
    }

    public void switchToAllHivesPipeline() {
        setPipeline(ALL_HIVES_PIPELINE);
    }

    public boolean canSeeHiveCell(HiveCell hiveCell) {
        boolean canSeeHiveCell = false;

        if (!latestStatusIsValid()) {
            return false;
        }

        List<LLResultTypes.FiducialResult> fiducials = internalLatestResult.getFiducialResults();
        if (fiducials == null) return false;

        for (LLResultTypes.FiducialResult fiducial : fiducials) {
            if (getHiveCellFromTagID(fiducial.getFiducialId()) == hiveCell) {
                canSeeHiveCell = true;
                break;
            }
        }

        return canSeeHiveCell;
    }

    public List<Integer> getTagIDsFromFiducials(List<LLResultTypes.FiducialResult> fiducials) {
        List<Integer> visibleTagIDs = new ArrayList<>();
        for (LLResultTypes.FiducialResult fiducial : fiducials) {
            visibleTagIDs.add(fiducial.getFiducialId());
        }

        return visibleTagIDs;
    }

    public boolean resultHasGoodTargets() {
        return (internalLatestResult != null && internalLatestResult.isValid());
    }

    public boolean latestStatusIsValid() {
        return (internalLatestStatus != null);
    }

    public int getCurrentPipelineID() {
        if (!latestStatusIsValid()) return -1;
        return internalLatestStatus.getPipelineIndex();
    }

    public boolean isOnTarget() {
        if (resultHasGoodTargets()) {
            return (Math.abs(internalLatestResult.getTx()) < X_ERROR_THRESHOLD &&
                    Math.abs(internalLatestResult.getTy()) < Y_ERROR_THRESHOLD
            );
        } else {
            return false;
        }
    }

    public double getDistanceCMFromHive() {
        if (!resultHasGoodTargets()) return 0;
        return (-16.48877 * getTa()) + 155.21188;
    }

    public double getTa() {
        if (resultHasGoodTargets()) {
            return internalLatestResult.getTa();
        } else {
            return 0;
        }
    }

    public double getXError() {
        if (resultHasGoodTargets()) {
            return internalLatestResult.getTx();
        } else {
            return 0;
        }
    }

    public double getYError() {
        if (resultHasGoodTargets()) {
            return internalLatestResult.getTy();
        } else {
            return 0;
        }
    }

    public void setPipeline(int pipelineID) {
        lastRequestedPipeline = pipelineID;
        timeSinceLastPipelineRequest.reset();
    }

    public ElapsedTime getTimeSinceLastPipelineRequest() {
        return timeSinceLastPipelineRequest;
    }

    public LLResult getLatestResult() {
        return internalLatestResult;
    }

    public void processTelemetry(Telemetry telemetry) {
        telemetry.addLine();
//        telemetry.addLine("--- Limelight ---");
        telemetry.addData("Distance to hive (CM)", this.getDistanceCMFromHive());

        if (!this.latestStatusIsValid()) {
            telemetry.addLine("!!! Limelight is unresponsive! may be disconnected");
            return;
        }

        telemetry.addData("Pipeline", this.getCurrentPipelineName());
        if (this.resultHasGoodTargets()) {
            telemetry.addData("On target", this.isOnTarget());
        } else {
            telemetry.addLine("!!! No good targets visible!");
        }
    }

    // --- Ivy ---

    public Command periodic() {
        return infinite(this::updateData);
    }
}
