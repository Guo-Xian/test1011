package frc.robot;

import edu.wpi.first.cameraserver.CameraServer;
import edu.wpi.first.cscore.HttpCamera;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.RobotController;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.networktables.PubSubOption;
import edu.wpi.first.networktables.StringPublisher;


public class Elastic {
    // HttpCamera limelightFeed = new HttpCamera("limelight", "http://limelight.local:5800");
    
    private static final StringPublisher selectedTabPublisher =
        NetworkTableInstance.getDefault()
            .getStringTopic("/Elastic/SelectedTab")
            .publish(PubSubOption.keepDuplicates(true));

    Elastic() {}

    public static void selectTab(String tabName) {
        selectedTabPublisher.set(tabName);
    }

    public void update() {
        SmartDashboard.putNumber("Power/BatteryVoltage", RobotController.getBatteryVoltage());
        SmartDashboard.putBoolean("Power/BrownedOut", RobotController.isBrownedOut());
        SmartDashboard.putNumber("Match/Time", DriverStation.getMatchTime());

        // CameraServer.startAutomaticCapture(limelightFeed);
    }
}