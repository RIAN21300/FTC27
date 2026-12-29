package org.firstinspires.ftc.teamcode;

import androidx.annotation.NonNull;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.Mechanisms.Intake;
import org.firstinspires.ftc.teamcode.Mechanisms.RobotCentricMecanum;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter;
import org.firstinspires.ftc.teamcode.Mechanisms.Transfer;

import java.util.Set;

import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.NextRobot;
import dev.nextftc.robot.triggers.CommandGamepad;

public class MainRobot implements NextRobot {
    public final RobotCentricMecanum drivetrain = new RobotCentricMecanum();
    public final Intake intake = new Intake();
    public final Shooter shooter = new Shooter();
    public final Transfer transfer = new Transfer();

    @NonNull
    @Override
    public Set<Mechanism> getMechanisms() {
        return Set.of(
                drivetrain,
                intake,
                shooter,
                transfer
        );
    }

    private Gamepad gamepad1, gamepad2;
    private CommandGamepad driver1, driver2;

    public void init(Gamepad gamepad1, Gamepad gamepad2) {
        this.gamepad1 = gamepad1;
        this.gamepad2 = gamepad2;
        driver1 = new CommandGamepad(this.gamepad1);
        driver2 = new CommandGamepad(this.gamepad2);

        drivetrain.init();
        shooter.init();
        intake.init();
        transfer.init();
    }

    public void manual() {
        drivetrain.manual(gamepad1);
        driver1.rightBumper().toggleOnTrue(intake.runToggle);
        driver1.leftBumper().toggleOnTrue(transfer.runMotorToggle);

        shooter.compression.run.schedule();
        shooter.turret.run.schedule();

        driver2.rightBumper().toggleOnTrue(shooter.flywheel.runToggle);
        driver2.leftBumper().whileTrue(transfer.runServo);

        driver2.dpadUp().onTrue(shooter.compression.increasePosition);
        driver2.dpadDown().onTrue(shooter.compression.decreasePosition);
        driver2.dpadLeft().onTrue(shooter.turret.decreasePhi);
        driver2.dpadRight().onTrue(shooter.turret.increasePhi);
    }

    @Override
    public void periodic() {

    }
}
