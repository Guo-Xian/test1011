package frc.robot.subsystems;

import org.wpilib.command2.SubsystemBase;
import org.wpilib.telemetry.Telemetry;
import frc.robot.LimelightHelpers;

public class Vision extends SubsystemBase {
    // 外接 Limelight 4 的 NetworkTables 名稱（預設 "limelight"）
    // LL4 已是 2027 系統：該 pipeline 的「使用經典 NT API」必須設為「是」才讀得到 tv/tx
    private static final String LIMELIGHT_NAME = "limelight";

    public boolean hasTarget() {
        return LimelightHelpers.getTV(LIMELIGHT_NAME);
    }

    /** 目標的水平角度（度），目標在準心右邊為正。 */
    public double getTx() {
        return LimelightHelpers.getTX(LIMELIGHT_NAME);
    }

    public void setPipeline(int index) {
        LimelightHelpers.setPipelineIndex(LIMELIGHT_NAME, index);
    }

    @Override
    public void periodic() {
        Telemetry.log("Vision/HasTarget", hasTarget());
        Telemetry.log("Vision/Tx", getTx());
    }
}
