package frc.robot;

import org.wpilib.vision.stream.CameraServer;
import org.wpilib.vision.camera.HttpCamera;
import org.wpilib.driverstation.MatchState;
import org.wpilib.driverstation.RobotState;
import org.wpilib.driverstation.Alliance;
import org.wpilib.driverstation.MatchType;
import org.wpilib.driverstation.DriverStationErrors;
import org.wpilib.driverstation.DriverStation;
import org.wpilib.system.RobotController;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.tunable.Tunable;
import org.wpilib.tunable.Selectable;
import org.wpilib.networktables.NetworkTableInstance;
import org.wpilib.networktables.PubSubOption;
import org.wpilib.networktables.StringPublisher;


public class Elastic {
    private static final StringPublisher selectedTabPublisher =
        NetworkTableInstance.getDefault()
            .getStringTopic("/Elastic/SelectedTab")
            .publish(PubSubOption.KEEP_DUPLICATES);

    Elastic() {}

    public static void selectTab(String tabName) {
        selectedTabPublisher.set(tabName);
    }

    public void update() {
        Telemetry.log("Power/BatteryVoltage", RobotController.getBatteryVoltage());
        Telemetry.log("Power/BrownedOut", RobotController.isBrownedOut());
        Telemetry.log("Match/Time", MatchState.getMatchTime());
    }
}