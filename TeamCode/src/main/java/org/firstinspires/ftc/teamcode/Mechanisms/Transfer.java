package org.firstinspires.ftc.teamcode.Mechanisms;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;
import static com.pedropathing.ivy.groups.Groups.*;

import org.firstinspires.ftc.teamcode.MainConfig;

import dev.nextftc.hardware.RobotController;
//import dev.nextftc.hardware.actuators.NextCRServo;
import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.hardware.actuators.NextServo;
import dev.nextftc.robot.Mechanism;

public class Transfer implements Mechanism {
    private final NextMotor motor = new NextMotor(
            RobotController.expansionHub(),
            MainConfig.Transfer.port
    );

//    private final NextCRServo crServo = new NextCRServo(
//            RobotController.controlHub(),
//            MainConfig.Transfer.servoPort
//    );

    private final NextServo servo = new NextServo(
            RobotController.controlHub(),
            MainConfig.Transfer.servoPort
    );

    public final Command runMotorToggle = Command.build()
            .setStart(() -> motor.setThrottle(MainConfig.Transfer.power))
            .setEnd(endCondition -> motor.setThrottle(0.0))
            .requiring(motor);

//    public final Command runCRServo = Command.build()
//            .setStart(() -> crServo.setPower(MainConfig.Transfer.servoPower))
//            .setEnd(endCondition -> crServo.setPower(0.0))
//            .requiring(crServo);

    public final Command runServo = sequential(
            instant(() -> servo.setPosition(MainConfig.Transfer.servoPosition[1])),
            Commands.waitMs(1500),
            instant(() -> servo.setPosition(MainConfig.Transfer.servoPosition[0]))
    );

    public void init() {
        servo.setPosition(MainConfig.Transfer.servoPosition[0]);
    }
}
