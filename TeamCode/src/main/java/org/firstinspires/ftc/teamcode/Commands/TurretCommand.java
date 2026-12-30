
package org.firstinspires.ftc.teamcode.Commands;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.behaviors.*;

import org.firstinspires.ftc.teamcode.Team6976HM2027;

import java.util.Set;

public class TurretCommand implements Command {

    private final Team6976HM2027 hwMap;
    private final double position;

    public TurretCommand(Team6976HM2027 hwMap, double position) {
        this.hwMap = hwMap;
        this.position = Math.max(0.0, Math.min(1.0, position));
    }

    @Override
    public void start() {
        hwMap.TurretServo.setPosition(position);
    }

    @Override
    public void execute() {
        // Servo holds its commanded position.
    }

    @Override
    public boolean done() {
        return true;
    }

    @Override
    public void end(EndCondition endCondition) {
        // Leave the servo at its commanded position.
    }

    @Override
    public Set<Object> requirements() {
        return Set.of(hwMap.TurretServo);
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
