package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;

public class Poses {
    /*
    All poses are defined without alliance in mind. Instead, they are defined using "left" and
    "right" sides of the field from the point of view of the drivers.

    This plays nice with PedroPathing's visualizer so feel free to use it to find Pose and Path
    coordinates.

                      FAR FROM GARDEN ("LEFT")
               ---------------------------------------
               | (0, 141.5)           (141.5, 141.5) |
           ->  |                                     |
  DRIVERS  ->  |           (70.75, 70.75)            |
   HERE    ->  |                                     |
               | (0, 0)                   (141.5, 0) |
               ---------------------------------------
                        NEAR GARDEN ("RIGHT")
     */

    private static final PoseFactory p = PoseFactory.degrees();

    public static final Pose rightCorner = p.of(8, 8, 90);
    public static final Pose leftCorner = p.of(8, 133, 270);

    public static final Pose rightStartingPose = p.of(58, 6, 90);
    public static final Pose leftStartingPose = p.of(58, 133, 270);

    public static final Pose rightHive = p.of(58, 22.75, 90);
    public static final Pose leftHive = p.of(58, 118, 270);

    public static final Pose controlPointToGarden = p.of(6, 40, 270);
    public static final Pose gardenCollect = p.of(6, 10, 270);

    public static final Pose rightParkSetup = p.of(25, 35, 90);
    public static final Pose rightPark = p.of(12, 94, 90);

    public static final Pose leftParkSetup = p.of(25, 115, 270);
    public static final Pose leftPark = p.of(12, 115, 0);

    public static final Pose helpingLeftHiveSetup = p.of(33, 30, 270);
    public static final Pose helpingLeftHive = p.of(33, 120, 280);
}
