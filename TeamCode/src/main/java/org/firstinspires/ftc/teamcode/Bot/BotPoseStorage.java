package org.firstinspires.ftc.teamcode.Bot;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Pedro.Poses;

import java.util.Locale;

public class BotPoseStorage {
    public static Pose botPose = Poses.rightPark;

    public static void processTelemetry(Telemetry telemetry) {
        telemetry.addLine();
//        telemetry.addLine("--- Bot Pose ---");
        telemetry.addLine(String.format(Locale.US, "Pose x: %.0f , y: %.0f",
                BotPoseStorage.botPose.x(), BotPoseStorage.botPose.y()));
    }
}
