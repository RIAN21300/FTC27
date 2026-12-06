package org.firstinspires.ftc.teamcode.Mechanisms;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.MainConfig;

import dev.nextftc.control.feedback.PIDCoefficients;
import dev.nextftc.control.feedback.PIDController;
import dev.nextftc.control.feedforward.SimpleFFCoefficients;
import dev.nextftc.control.feedforward.SimpleFeedforward;
import dev.nextftc.hardware.RobotController;
import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.hardware.actuators.NextServo;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.Telemetry;
import dev.nextftc.units.measuretypes.Angle;
import dev.nextftc.units.Units;

public class Shooter implements Mechanism {
    public static class Flywheel {
        private final NextMotor motor = new NextMotor(
                RobotController.expansionHub(),
                MainConfig.Shooter.Flywheel.port,
                new Angle(MainConfig.Shooter.Flywheel.anglePerCount, Units.Radians)
        );

        private final PIDController pid = new PIDController(new PIDCoefficients(
                MainConfig.Shooter.Flywheel.PIDCoefficient.kP,
                MainConfig.Shooter.Flywheel.PIDCoefficient.kI,
                MainConfig.Shooter.Flywheel.PIDCoefficient.kD
        ));
        private final SimpleFeedforward ff = new SimpleFeedforward(new SimpleFFCoefficients(
                MainConfig.Shooter.Flywheel.FFCoefficient.kS,
                MainConfig.Shooter.Flywheel.FFCoefficient.kV
        ));

        public double velocity() {
            return motor.getEncoderVelocity().getMagnitude();
        }
        public double error() {
            return MainConfig.Shooter.Flywheel.desiredVelocity - velocity();
        }

        public void init() {
            motor.setDirection(NextMotor.Direction.REVERSE);
        }

        public final Command runToggle = Command.build()
                .setExecute(() -> motor.setThrottle(Range.clip(
                        ff.calculate(MainConfig.Shooter.Flywheel.desiredVelocity) + pid.calculate(error()),
                        -1.0,
                        1.0
                )))
                .setEnd(endCondition -> motor.setThrottle(0.0))
                .requiring(motor);
    }

    public static class Compression {
        private final NextServo servo = new NextServo(
                RobotController.controlHub(),
                MainConfig.Shooter.Compression.servoPort
        );

        public final Command increasePosition = Commands.instant(() -> MainConfig.Shooter.Compression.position += 0.05);
        public final Command decreasePosition = Commands.instant(() -> MainConfig.Shooter.Compression.position -= 0.05);
        public final Command run = Commands.infinite(() -> servo.setPosition(MainConfig.Shooter.Compression.position));
    }

    public static class Turret {
        private final NextMotor motor = new NextMotor(
                RobotController.expansionHub(),
                MainConfig.Shooter.Turret.port,
                new Angle(MainConfig.Shooter.Turret.anglePerCount, Units.Radians)
        );

        private final PIDController pidTheta = new PIDController(new PIDCoefficients(
                MainConfig.Shooter.Turret.PIDCoefficient.kP,
                MainConfig.Shooter.Turret.PIDCoefficient.kI,
                MainConfig.Shooter.Turret.PIDCoefficient.kD
        ));

        private double theta() {
            return motor.getEncoderPosition().getMagnitude();
        }

        private double errorTheta() {
            return MainConfig.Shooter.Turret.desiredTheta - theta();
        }

        public void updateDesiredTheta(double input) {
            MainConfig.Shooter.Turret.desiredTheta += input * 5e-2;
            MainConfig.Shooter.Turret.desiredTheta = Range.clip(
                    MainConfig.Shooter.Turret.desiredTheta,
                    -3.14,
                    3.14
            );
        }

        public void periodic() {
            motor.setThrottle(Range.clip(
                    pidTheta.calculate(errorTheta()),
                    -1.0,
                    1.0
            ));
        }
    }

    public final Flywheel flywheel = new Flywheel();
    public final Compression compression = new Compression();
    public final Turret turret = new Turret();

    public void init() {
        flywheel.init();
    }

    @Override
    public void periodic() {
        turret.periodic();

        Telemetry.log("Shooter Flywheel velocity", flywheel.velocity());
        Telemetry.log("max velocity", MainConfig.Shooter.Flywheel.maxVelocity);
        Telemetry.log("zero", 0);
        Telemetry.log("desired velocity", MainConfig.Shooter.Flywheel.desiredVelocity);
        Telemetry.log("ff", flywheel.ff.calculate(MainConfig.Shooter.Flywheel.desiredVelocity));
        Telemetry.log("error", flywheel.error());
        Telemetry.log("pid", flywheel.pid.calculate(flywheel.error()));
        Telemetry.log("power", flywheel.motor.getThrottle());

        Telemetry.log("Compression position", MainConfig.Shooter.Compression.position);
    }
}