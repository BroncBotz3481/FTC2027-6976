
package org.firstinspires.ftc.teamcode.Commands;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.behaviors.*;

import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.Team6976HM2027;

import java.util.Set;

public class FlowerIntakeCommand implements Command {

    private final Team6976HM2027 hwMap;

    public FlowerIntakeCommand(Team6976HM2027 hwMap) {
        this.hwMap = hwMap;
    }

    @Override
    public void start() {
        // Lower the flower bar
        hwMap.LeftFlowerBarServo.setPosition(
                Constants.FlowerBar.LOWERED_LEFT_POSITION);

        hwMap.RightFlowerBarServo.setPosition(
                Constants.FlowerBar.LOWERED_RIGHT_POSITION);

        // Run intake and transfer
        hwMap.IntakeMotor.setPower(
                Constants.Intake.INTAKE_IN_POWER);

        hwMap.TransferMotor.setPower(
                Constants.Intake.TRANSFER_FORWARD_POWER);
    }

    @Override
    public void execute() {
        // Motors continue running.
    }

    @Override
    public boolean done() {
        return false;
    }

    @Override
    public void end(EndCondition endCondition) {
        // Stop intake and transfer
        hwMap.IntakeMotor.setPower(
                Constants.Intake.STOP_POWER);

        hwMap.TransferMotor.setPower(
                Constants.Intake.TRANSFER_STOP_POWER);

        // Raise flower bar
        hwMap.LeftFlowerBarServo.setPosition(
                Constants.FlowerBar.RAISED_LEFT_POSITION);

        hwMap.RightFlowerBarServo.setPosition(
                Constants.FlowerBar.RAISED_RIGHT_POSITION);
    }

    @Override
    public Set<Object> requirements() {
        return Set.of(
                hwMap.LeftFlowerBarServo,
                hwMap.RightFlowerBarServo,
                hwMap.IntakeMotor,
                hwMap.TransferMotor
        );
    }

    @Override
    public int priority() {
        return 0;
    }

    @Override
    public InterruptedBehavior interruptedBehavior() {
        return InterruptedBehavior.END;
    }

    @Override
    public BlockedBehavior blockedBehavior() {
        return BlockedBehavior.CANCEL;
    }

    @Override
    public ConflictBehavior conflictBehavior() {
        return ConflictBehavior.OVERRIDE;
    }
}
