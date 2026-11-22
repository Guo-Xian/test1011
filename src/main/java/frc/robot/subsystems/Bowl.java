// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.
package frc.robot.subsystems;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

import static edu.wpi.first.units.Units.*;

import java.lang.reflect.Constructor;

import com.ctre.phoenix6.StatusCode;
import com.ctre.phoenix6.configs.*;
import com.ctre.phoenix6.controls.PositionDutyCycle;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.GravityTypeValue;
import com.ctre.phoenix6.signals.NeutralModeValue;

import frc.robot.*;


public class Bowl extends SubsystemBase {
  private final TalonFX m_fx = new TalonFX(Constants.BowlConstants.kBowlMotor_ID); 
  private final PositionDutyCycle m_mmReq = new PositionDutyCycle(0);

  // ----------------------------------------------------------------------------------------------------
 
  /** Creates a new ExampleSubsystem. */
  private final TalonFXConfiguration cfg = new TalonFXConfiguration()
  .withMotorOutput(
    new MotorOutputConfigs()
          .withNeutralMode(NeutralModeValue.Brake)
          .withPeakForwardDutyCycle(Constants.BowlConstants.OutputSpeed)
          .withPeakReverseDutyCycle(- Constants.BowlConstants.OutputSpeed)
  )
  .withCurrentLimits(
    new CurrentLimitsConfigs()
          .withStatorCurrentLimit(Amps.of(100))
  )
  .withSlot0(
      new Slot0Configs()
          .withKP(Constants.BowlConstants.kp)
          .withKI(Constants.BowlConstants.ki)
          .withKD(Constants.BowlConstants.kd)
          .withKS(Constants.BowlConstants.ks)
          .withKV(Constants.BowlConstants.kv)
          .withKA(Constants.BowlConstants.ka)
          .withKG(Constants.BowlConstants.kg)
          .withGravityType(GravityTypeValue.Arm_Cosine)
  )
  .withSlot1(
      new Slot1Configs()
          // .withKP(Constants.BowlConstants.kp1)
          // .withKI(Constants.BowlConstants.ki1)
          // .withKD(Constants.BowlConstants.kd1)
          // .withKS(Constants.BowlConstants.ks1)
          // .withKV(Constants.BowlConstants.kv1)
          // .withKA(Constants.BowlConstants.ka1)
          // .withKG(Constants.BowlConstants.kg1)
          // .withGravityType(GravityTypeValue.Arm_Cosine)
  )
  .withVoltage(
    new VoltageConfigs()
          .withPeakForwardVoltage(8)
          .withPeakReverseVoltage(-8)
  )   
  .withFeedback(
      new FeedbackConfigs()
          .withSensorToMechanismRatio(23)
           
  )
  .withHardwareLimitSwitch(
      new HardwareLimitSwitchConfigs()
          .withForwardLimitEnable(true)
          .withReverseLimitEnable(true)
  )
  .withSoftwareLimitSwitch(
      new SoftwareLimitSwitchConfigs()
          .withForwardSoftLimitEnable(false)
          // .withForwardSoftLimitThreshold(Rotations.of(Constants.BowlConstants.kDegrees_M ax))
          .withReverseSoftLimitEnable(false)
          // .withReverseSoftLimitThreshold(Rotations.of(Constants.BowlConstants.kDegrees_Min))
  );
  
  public Bowl() {
    StatusCode status = StatusCode.StatusCodeNotInitialized;
    for (int i = 0; i < 5; ++i) {
      status = m_fx.getConfigurator().apply(cfg);
      if (status.isOK()) break;
    }
    if (!status.isOK()) {
      System.out.println("Could not configure device. Error: " + status.toString());
    }
  }

  // ----------------------------------------------------------------------------------------------------
  public Command PourTheBall(double DD){
    return PourTheBall(DD, 0);
  }

  public Command PourTheBall(double DD, int SlotID){
    return Commands.runOnce(() ->
      m_fx.setControl(m_mmReq.withPosition(DD).withSlot(SlotID))
    );
  }

  // ----------------------------------------------------------------------------------------------------
  /**
   * Example command factory method.
   *
   * @return a command
   */
  public Command exampleMethodCommand() {
    // Inline construction of command goes here.
    // Subsystem::RunOnce implicitly requires `this` subsystem.
    return runOnce(
        () -> {
          /* one-time action goes here */
        });
  }

  /**
   * An example method querying a boolean state of the subsystem (for example, a digital sensor).
   *
   * @return value of some boolean subsystem state, such as a digital sensor.
   */
  public boolean exampleCondition() {
    // Query some boolean state, such as a digital sensor.
    return false;
  }

  @Override
  public void periodic() {
    // This method will be called once per scheduler run
    
  }

  @Override
  public void simulationPeriodic() {
    // This method will be called once per scheduler run during simulation
  }
}
