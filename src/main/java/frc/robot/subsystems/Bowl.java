// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.
package frc.robot.subsystems;

import org.wpilib.command2.Command;
import org.wpilib.command2.Commands;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.command2.button.Trigger;

import static org.wpilib.units.Units.*;

import java.lang.reflect.Constructor;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.StatusCode;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.configs.*;
import com.ctre.phoenix6.controls.DutyCycleOut;
import com.ctre.phoenix6.controls.PositionDutyCycle;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.GravityTypeValue;
import com.ctre.phoenix6.signals.NeutralModeValue;

import org.wpilib.units.measure.AngularVelocity;
import org.wpilib.units.measure.Current;

import frc.robot.*;
import frc.robot.generated.TunerConstants;


public class Bowl extends SubsystemBase {
  private final TalonFX m_fx = new TalonFX(Constants.BowlConstants.kBowlMotor_ID, TunerConstants.kCANBus);
  private final PositionDutyCycle m_mmReq = new PositionDutyCycle(0);

  /* status signals used to detect the calibration hard stop */
  private final StatusSignal<AngularVelocity> m_velocity = m_fx.getVelocity(false);
  private final StatusSignal<Current> m_torqueCurrent = m_fx.getTorqueCurrent(false);

  /** Slowly drives toward the rest position, ignoring limits, for zero calibration. */
  private final DutyCycleOut calibrationRequest = new DutyCycleOut(-0.08)
        .withIgnoreHardwareLimits(true)
        .withIgnoreSoftwareLimits(true);

  /** Trigger to detect when the bowl drives into its hard stop. */
  public final Trigger isHardStop = new Trigger(() ->
        m_velocity.getValue().abs(RotationsPerSecond) < 1 &&
            m_torqueCurrent.getValue().abs(Amps) > 10
  ).debounce(0.1);
  // ----------------------------------------------------------------------------------------------------
 
  /** Creates a new ExampleSubsystem. */
  private final TalonFXConfiguration cfg = new TalonFXConfiguration()
  .withMotorOutput(
    new MotorOutputConfigs()
          .withNeutralMode(NeutralModeValue.Brake)
          .withPeakForwardDutyCycle(Constants.BowlConstants.OutputSpeed_F)
          .withPeakReverseDutyCycle(- Constants.BowlConstants.OutputSpeed_R)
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
  // )
  // .withAudio(
  //   new AudioConfigs()
  //         .withAllowMusicDurDisable(true)
  //         .withBeepOnBoot(false)
  //         .withBeepOnConfig(false)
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
  /**
   * Recalibrates the bowl's zero point. Slowly drives it toward the rest
   * position until a drop in velocity and a spike in stator current
   * indicate it has hit the hard stop, then zeros the sensor there.
   *
   * @return Command to run
   */
  public Command calibrateZero() {
      return run(() -> m_fx.setControl(calibrationRequest))
      .until(isHardStop)
      .andThen(
          run(() -> m_fx.setControl(new DutyCycleOut(0))).withTimeout(0.25)
              .finallyDo(() -> m_fx.setPosition(Constants.BowlConstants.kDegrees_Zero))
      );
  }
  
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
    BaseStatusSignal.refreshAll(m_velocity, m_torqueCurrent);
  }

  @Override
  public void simulationPeriodic() {
    // This method will be called once per scheduler run during simulation
  }
}
