package org.firstinspires.ftc.teamcode.Commands;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.behaviors.*;

import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.Team6976HM2027;

import java.util.Set;

/**
 * Runs both shooter motors using the same voltage-compensated kS + kV + kP
 * control used in Team6976TeleOp2027.
 *
 * The command keeps running until it is interrupted/cancelled. When it ends,
 * both shooter motors are stopped.
 */
public class ShootCommand implements Command {

    private final Team6976HM2027 hwMap;
    private final VoltageSensor voltageSensor;
    private final boolean cornerShooting;
    private final double addedPower;

    private double frontTargetTPS;
    private double backTargetTPS;

    // Runtime-tunable feedforward/P values, initialized from shared constants.
    private double frontKs = Constants.Shooter.FRONT_KS_VOLTS;
    private double frontKv = Constants.Shooter.FRONT_KV_VOLTS_PER_TPS;
    private double frontKp = Constants.Shooter.FRONT_KP_VOLTS_PER_TPS;

    private double backKs = Constants.Shooter.BACK_KS_VOLTS;
    private double backKv = Constants.Shooter.BACK_KV_VOLTS_PER_TPS;
    private double backKp = Constants.Shooter.BACK_KP_VOLTS_PER_TPS;

    /**
     * @param hwMap robot hardware object, already mapped before scheduling
     * @param voltageSensor battery voltage sensor from the OpMode hardwareMap
     * @param cornerShooting true to use the high/corner preset; false for normal
     * @param addedPower adjustable TPS offset, e.g. 500 from your TeleOp
     */
    public ShootCommand(
            Team6976HM2027 hwMap,
            VoltageSensor voltageSensor,
            boolean cornerShooting,
            double addedPower) {

        this.hwMap = hwMap;
        this.voltageSensor = voltageSensor;
        this.cornerShooting = cornerShooting;
        this.addedPower = addedPower;
    }

    /**
     * Convenience constructor using the default shooter offset.
     */
    public ShootCommand(
            Team6976HM2027 hwMap,
            VoltageSensor voltageSensor,
            boolean cornerShooting) {

        this(
                hwMap,
                voltageSensor,
                cornerShooting,
                Constants.Shooter.DEFAULT_VELOCITY_OFFSET_TPS
        );
    }

    @Override
    public void start() {
        double frontBaseTPS = cornerShooting
                ? Constants.Shooter.FRONT_HIGH_TPS
                : Constants.Shooter.FRONT_LOW_TPS;

        double backBaseTPS = cornerShooting
                ? Constants.Shooter.BACK_HIGH_TPS
                : Constants.Shooter.BACK_LOW_TPS;

        frontTargetTPS = frontBaseTPS + addedPower;
        backTargetTPS = backBaseTPS + addedPower;

        hwMap.frontShooter.setMode(
                com.qualcomm.robotcore.hardware.DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        hwMap.backShooter.setMode(
                com.qualcomm.robotcore.hardware.DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    @Override
    public void execute() {
        double batteryVolts = voltageSensor.getVoltage();

        if (batteryVolts <= 0) {
            batteryVolts = Constants.Shooter.FALLBACK_BATTERY_VOLTS;
        }

        double frontActual = hwMap.frontShooter.getVelocity();
        double frontError = frontTargetTPS - frontActual;

        double frontVolts = (frontKs * Math.signum(frontTargetTPS))
                + (frontKv * frontTargetTPS)
                + (frontKp * frontError);

        double backActual = hwMap.backShooter.getVelocity();
        double backError = backTargetTPS - backActual;

        double backVolts = (backKs * Math.signum(backTargetTPS))
                + (backKv * backTargetTPS)
                + (backKp * backError);

        double frontPower = Math.max(
                Constants.Shooter.MIN_MOTOR_POWER,
                Math.min(
                        Constants.Shooter.MAX_MOTOR_POWER,
                        frontVolts / batteryVolts
                )
        );

        double backPower = Math.max(
                Constants.Shooter.MIN_MOTOR_POWER,
                Math.min(
                        Constants.Shooter.MAX_MOTOR_POWER,
                        backVolts / batteryVolts
                )
        );

        hwMap.frontShooter.setPower(frontPower);
        hwMap.backShooter.setPower(backPower);
    }

    @Override
    public boolean done() {
        // Keep regulating shooter velocity until the command is cancelled.
        return false;
    }

    @Override
    public void end(EndCondition endCondition) {
        hwMap.frontShooter.setPower(Constants.Shooter.MIN_MOTOR_POWER);
        hwMap.backShooter.setPower(Constants.Shooter.MIN_MOTOR_POWER);
    }

    @Override
    public Set<Object> requirements() {
        // Replace with your shooter subsystem requirement if you have one.
        return Set.of(hwMap.frontShooter, hwMap.backShooter);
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
