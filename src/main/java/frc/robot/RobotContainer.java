// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import static org.wpilib.units.Units.*;

import com.ctre.phoenix6.swerve.SwerveModule.DriveRequestType;
import com.ctre.phoenix6.signals.RGBWColor;
import com.ctre.phoenix6.swerve.SwerveRequest;

import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.driverstation.Joystick;
import org.wpilib.command2.Command;
import org.wpilib.command2.Commands;
import org.wpilib.command2.button.CommandDualSenseController;
import org.wpilib.command2.button.RobotModeTriggers;
import org.wpilib.command2.sysid.SysIdRoutine.Direction;

import org.wpilib.vision.stream.CameraServer;
import org.wpilib.vision.camera.MjpegServer;
import org.wpilib.vision.camera.UsbCamera;

import frc.robot.generated.TunerConstants;
import frc.robot.subsystems.*;

public class RobotContainer {
    private double MaxSpeed = 0.1 * TunerConstants.kSpeedAt12Volts.in(MetersPerSecond); // kSpeedAt12Volts desired top speed
    private double MaxAngularRate = RotationsPerSecond.of(0.3).in(RadiansPerSecond); // 3/4 of a rotation per second max angular velocity

    /* Setting up bindings for necessary control of the swerve drive platform */
    private final SwerveRequest.FieldCentric drive = new SwerveRequest.FieldCentric()
            .withDeadband(MaxSpeed * 0.1).withRotationalDeadband(MaxAngularRate * 0.1) // Add a 10% deadband
            .withDriveRequestType(DriveRequestType.OpenLoopVoltage); // Use open-loop control for drive motors
    private final SwerveRequest.SwerveDriveBrake brake = new SwerveRequest.SwerveDriveBrake();
    private final SwerveRequest.PointWheelsAt point = new SwerveRequest.PointWheelsAt();

    private final Telemetry logger = new Telemetry(MaxSpeed);

    private final CommandDualSenseController joystick = new CommandDualSenseController(Constants.OperatorConstants.kDriverControllerPort);

    public final CommandSwerveDrivetrain drivetrain = TunerConstants.createDrivetrain();

    public final Bowl m_Bowl = new Bowl();
    //public final Elevator m_Elevator = new Elevator();
    public final LEDone m_Ledone = new LEDone();
    public final LEDtwo m_Ledtwo = new LEDtwo();
    public final Vision m_Vision = new Vision();

    public RobotContainer() {
        configureBindings();

        // UsbCamera cam = CameraServer.startAutomaticCapture("SWYFT", 0);
        // cam.setResolution(320, 240);
        // cam.setFPS(30);

        // MjpegServer server = (MjpegServer) CameraServer.getServer();
        // server.setFPS(30);
    }

    private void configureBindings() {
        // Note that X is defined as forward according to WPILib convention,
        // and Y is defined as to the left according to WPILib convention.
        drivetrain.setDefaultCommand(
            // Drivetrain will execute this command periodically
            drivetrain.applyRequest(() ->
                drive.withVelocityX(-joystick.getLeftY() * MaxSpeed) // Drive forward with negative Y (forward)
                    .withVelocityY(-joystick.getLeftX() * MaxSpeed) // Drive left with negative X (left)
                    .withRotationalRate(-joystick.getRightX() * MaxAngularRate) // Drive counterclockwise with negative X (left)
            )
        );

        // Idle while the robot is disabled. This ensures the configured
        // neutral mode is applied to the drive motors while disabled.
        final var idle = new SwerveRequest.Idle();
        RobotModeTriggers.disabled().whileTrue(
            drivetrain.applyRequest(() -> idle).ignoringDisable(true)
        );

        // joystick.a().whileTrue(drivetrain.applyRequest(() -> brake));
        // joystick.b().whileTrue(drivetrain.applyRequest(() ->
        //     point.withModuleDirection(new Rotation2d(-joystick.getLeftY(), -joystick.getLeftX()))
        // ));

        // Run SysId routines when holding back/start and X/Y.
        // Note that each routine should be run exactly once in a single log.
        // joystick.back().and(joystick.y()).whileTrue(drivetrain.sysIdDynamic(Direction.kForward));
        // joystick.back().and(joystick.x()).whileTrue(drivetrain.sysIdDynamic(Direction.kReverse));
        // joystick.start().and(joystick.y()).whileTrue(drivetrain.sysIdQuasistatic(Direction.kForward));
        // joystick.start().and(joystick.x()).whileTrue(drivetrain.sysIdQuasistatic(Direction.kReverse));

        // Reset the field-centric heading on left bumper press.
        joystick.create().onTrue(drivetrain.runOnce(drivetrain::seedFieldCentric));

        // Elevator + Bowl go down/toward hard stop and reset zero together
        // joystick.options().onTrue(
        //     Commands.parallel(
        //         m_Elevator.calibrateZero(),
        //         m_Bowl.calibrateZero()
        //     )
        // );

        // joystick.dpadUp().onTrue(m_Elevator.goToSetpoint(Elevator.Setpoint.Top));
        // joystick.dpadLeft().onTrue(m_Elevator.goToSetpoint(Elevator.Setpoint.L));
        // joystick.dpadRight().onTrue(m_Elevator.goToSetpoint(Elevator.Setpoint.R));
        // joystick.dpadDown().onTrue(m_Elevator.goToSetpoint(Elevator.Setpoint.Ground));

        joystick.circle().onTrue(m_Bowl.PourTheBall(Constants.BowlConstants.kDegrees_Pour));
        joystick.cross().onTrue(m_Bowl.PourTheBall(Constants.BowlConstants.kDegrees_hold));

        // Slot 1
        // joystick.circle().and(joystick.povUp()).onTrue(
        //     Commands.sequence(            
        //         m_Elevator.goToSetpoint(Elevator.Setpoint.Top)
        //             .until(() -> m_Elevator.getPosition33()
        //                 .isNear(Elevator.Setpoint.Top.target, Rotations.of(0.1))),
        //     m_Bowl.PourTheBall(Constants.BowlConstants.kDegrees_Pour))
        // );


        drivetrain.registerTelemetry(logger::telemeterize);
        //m_Elevator.setDefaultCommand(m_Elevator.holdPosition());
    }

    public Command getAutonomousCommand() {
        // Simple drive forward auton
        final var idle = new SwerveRequest.Idle();
        return Commands.sequence(
            // Reset our field centric heading to match the robot
            // facing away from our alliance station wall (0 deg).
            drivetrain.runOnce(() -> drivetrain.seedFieldCentric(Rotation2d.ZERO)),
            // Then slowly drive forward (away from us) for 5 seconds.
            drivetrain.applyRequest(() ->
                drive.withVelocityX(0.5)
                    .withVelocityY(0)
                    .withRotationalRate(0)
            )
            .withTimeout(5.0),
            // Finally idle for the rest of auton
            drivetrain.applyRequest(() -> idle)
        );
    }
}
