// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import java.lang.reflect.Array;

import com.ctre.phoenix6.signals.RGBWColor;

/**
 * The Constants class provides a convenient place for teams to hold robot-wide numerical or boolean
 * constants. This class should not be used for any other purpose. All constants should be declared
 * globally (i.e. public static). Do not put anything functional in this class.
 *
 * <p>It is advised to statically import this class (or one of its inner classes) wherever the
 * constants are needed, to reduce verbosity.
 */
public final class Constants {
  public static class OperatorConstants {
    public static final int kDriverControllerPort = 0;
  }

  // public static class CanIds  {
  //   // public static final int kTestMotor_ID = 9;
  //   // public static final int k = 2;
  // }
  
  // Elevator
  public static class ElevatorConstants {
    public static final int LeftMotor_ID = 43;
    public static final int RightMotor_ID = 44;

    public static final double kTop = 4;
    public static final double kL = 3.5;
    public static final double kR = 2.5; 
    public static final double kDow = 0.5; 

    public static final double kp = 8;
    public static final double ki = 0;
    public static final double kd = 0.25;
    public static final double ks = 0.1;
    public static final double kv = 0;
    public static final double ka = 0;
    public static final double kg = 3.5;
        
    // public static final double kp1 = 1;
    // public static final double ki1 = 0;
    // public static final double kd1 = 0;
    // public static final double ks1 = 0;
    // public static final double kv1 = 0;
    // public static final double ka1 = 0;
    // public static final double kg1 = 0;

    public static final double kvelocity = 2;
    public static final double kacc = 20;
    public static final double kJerk = 200;
  }

  // Bowl
  public static class BowlConstants {
    public static final int kBowlMotor_ID = 29;

    public static final double kDegrees_Zero = 0;
    public static final double kDegrees_hold = 0.015;
    public static final double kDegrees_Pour = 0.1;
    // public static final double kDegrees_Max = 0.06;
    // public static final double kDegrees_Min = -0.08;
    
    public static final double OutputSpeed_F = 0.09;
    public static final double OutputSpeed_R = 0.13;

    public static final double kp = 35;
    public static final double ki = 0;
    public static final double kd = 0.1;
    public static final double ks = 0.01;
    public static final double kv = 2.1;
    public static final double ka = 0;
    public static final double kg = 2;

    // public static final double kp1 = 1;
    // public static final double ki1 = 0;
    // public static final double kd1 = 0;
    // public static final double ks1 = 0;
    // public static final double kv1 = 0;
    // public static final double ka1 = 0;
    // public static final double kg1 = 0;

    // public static final double kVelocity = 0.1;
    // public static final double kAcc = 0.1;
    // public static final double kJerk = 0;
  }

  // LED
  public static class LEDConstants {
    public static final int LEDone_ID = 1;
    public static final int LEDtwo_ID = 2;
    public static final double LED_Brightness = 1;
    public static final RGBWColor setColor = new RGBWColor(138,43,226, 0);
    // public static final RGBWColor setColor = new RGBWColor(0, 0, 0, 0);
    public static final int[] LED_Number = {308, 7};
  }

  // Vision
  // public static class VisionID {
  //   public static final String kCCD_ID= "limelight";
  // }
  // public static class VisionConstants {
  //   public static final float kP = 1;
  //   public static final float kI = 0;
  //   public static final float kD = 0;
  //   public static final float kMaxAngSpeed = 5;
  //   public static final float ktx = 2; 
  // }
}
