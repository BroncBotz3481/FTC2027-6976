package org.firstinspires.ftc.teamcode.Commands;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.Team6976HM2027;

@TeleOp
public class FlywheelMechansim extends OpMode {
    Team6976HM2027 robot = new Team6976HM2027();
    VoltageSensor voltageSensor;
    // Front Shooter presets
    public double highVelocity = 1120;
    public double lowVelocity = 950;
    // Back Counter-Roller presets
    public double backHighVelocity = 1120;
    public double backLowVelocity = 950;
    public double curTargetVelocity = lowVelocity;
    public double curBackTargetVelocity = backLowVelocity;
    // Starting with your updated TeleOp gains
    double frontKs = 1.7;
    double frontKv = 0.004;
    double frontKp = 0.015;
    double backKs = 0.839;
    double backKv = 0.0043;
    double backKp = 0.015;
    boolean tuningBack = false; // GP1 A toggles between Front and Back
    boolean tuningKs = false;   // GP1 RB toggles between tuning kV (default) and kS
    double[] stepSizes = {0.1, 0.01, 0.001, 0.0001};
    double[] VelocitystepSizes = {1000, 100, 50, 10, 1};
    int stepIndex = 2; // Starts at 0.001
    int VelocitystepIndexstepIndex = 3; // Starts at 10
    double isNeg = 1;
    double turretPosition = 0.58;
    @Override
    public void init() {
        robot.Map(hardwareMap);
        voltageSensor = hardwareMap.voltageSensor.iterator().next();
        // Enable AUTO bulk caching for faster, consistent loop times
        for (LynxModule module : hardwareMap.getAll(LynxModule.class)) {
            module.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);
        }
        // Match Team6976TeleOp2027: RUN_WITHOUT_ENCODER + FLOAT
        robot.frontShooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        robot.backShooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        robot.frontShooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        robot.backShooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        telemetry.addLine("Init Complete");
    }
    private void runShooterVoltageCompensated(double frontTargetTPS, double backTargetTPS) {
        double batteryVolts = voltageSensor.getVoltage();
        if (batteryVolts <= 0) batteryVolts = 12.0;
        // Front Shooter
        double frontActual = robot.frontShooter.getVelocity();
        double frontError = frontTargetTPS - frontActual;
        double frontVolts = (frontKs * Math.signum(frontTargetTPS))
                + (frontKv * frontTargetTPS)
                + (frontKp * frontError);
        // Back Counter-Roller
        double backActual = robot.backShooter.getVelocity();
        double backError = backTargetTPS - backActual;
        double backVolts = (backKs * Math.signum(backTargetTPS))
                + (backKv * backTargetTPS)
                + (backKp * backError);
        // Clamp between 0.0 and 1.0 (matches Team6976TeleOp2027 — no reverse-braking jitter)
        robot.frontShooter.setPower(Math.max(0.0, Math.min(1.0, frontVolts / batteryVolts)));
        robot.backShooter.setPower(Math.max(0.0, Math.min(1.0, backVolts / batteryVolts)));
    }
    @Override
    public void loop() {
        // GP1 A: Switch which motor you are tuning (frontShooter vs backShooter)
        if (gamepad1.aWasPressed()) {
            tuningBack = !tuningBack;
        }
        // GP1 Right Bumper: Switch D-Pad Left/Right between kV and kS
        if (gamepad1.rightBumperWasPressed()) {
            tuningKs = !tuningKs;
        }
        // GP1 Y: Toggle High (1120) / Low (950) velocity presets
        if (gamepad1.yWasPressed()) {
            if (curTargetVelocity == highVelocity) {
                curTargetVelocity = lowVelocity;
                curBackTargetVelocity = backLowVelocity;
            } else {
                curTargetVelocity = highVelocity;
                curBackTargetVelocity = backHighVelocity;
            }
        }
        // GP2 Bumpers: Adjust target velocity for the currently selected motor
        if (gamepad2.rightBumperWasPressed()) {
            if (tuningBack) {
                curBackTargetVelocity += VelocitystepSizes[VelocitystepIndexstepIndex];
            } else {
                curTargetVelocity += VelocitystepSizes[VelocitystepIndexstepIndex];
            }
        }
        if (gamepad2.leftBumperWasPressed()) {
            if (tuningBack) {
                curBackTargetVelocity -= VelocitystepSizes[VelocitystepIndexstepIndex];
            } else {
                curTargetVelocity -= VelocitystepSizes[VelocitystepIndexstepIndex];
            }
        }
        // GP2 B: Change velocity step size
        if (gamepad2.bWasPressed()) {
            VelocitystepIndexstepIndex = (VelocitystepIndexstepIndex + 1) % VelocitystepSizes.length;
        }
        // GP1 B: Change gain step size
        if (gamepad1.bWasPressed()) {
            stepIndex = (stepIndex + 1) % stepSizes.length;
        }
        // GP1 D-Pad Left/Right: Adjust kV (or kS if toggled with GP1 RB)
        if (gamepad1.dpadLeftWasPressed()) {
            if (tuningBack) {
                if (tuningKs) backKs -= stepSizes[stepIndex];
                else backKv -= stepSizes[stepIndex];
            } else {
                if (tuningKs) frontKs -= stepSizes[stepIndex];
                else frontKv -= stepSizes[stepIndex];
            }
        }
        if (gamepad1.dpadRightWasPressed()) {
            if (tuningBack) {
                if (tuningKs) backKs += stepSizes[stepIndex];
                else backKv += stepSizes[stepIndex];
            } else {
                if (tuningKs) frontKs += stepSizes[stepIndex];
                else frontKv += stepSizes[stepIndex];
            }
        }
        // GP1 D-Pad Up/Down: Adjust kP
        if (gamepad1.dpadDownWasPressed()) {
            if (tuningBack) backKp -= stepSizes[stepIndex];
            else frontKp -= stepSizes[stepIndex];
        }
        if (gamepad1.dpadUpWasPressed()) {
            if (tuningBack) backKp += stepSizes[stepIndex];
            else frontKp += stepSizes[stepIndex];
        }
        // Transfer & Intake
        if (gamepad1.x) {
            robot.TransferMotor.setPower(-1.0 * isNeg);
        } else {
            robot.TransferMotor.setPower(0);
        }
        if (gamepad1.left_trigger_pressed) {
            robot.IntakeMotor.setPower(-1 * isNeg);
        }
        if (gamepad1.leftBumperWasPressed()) {
            robot.IntakeMotor.setPower(0 * isNeg);
        }
        // Turret
        if (gamepad2.dpadUpWasPressed()) {
            robot.TurretServo.setPosition(turretPosition);
        }
        if (gamepad2.dpadRightWasPressed()) {
            robot.TurretServo.setPosition(0.52);
        }
        if (gamepad2.dpadDownWasPressed()) {
            robot.TurretServo.setPosition(turretPosition);
        }
        if (gamepad2.dpadLeftWasPressed()) {
            robot.TurretServo.setPosition(0.6425);
        }
        runShooterVoltageCompensated(curTargetVelocity, curBackTargetVelocity);
        double curVelocity = robot.frontShooter.getVelocity();
        double error = curTargetVelocity - curVelocity;
        double curBackVelocity = robot.backShooter.getVelocity();
        double backError = curBackTargetVelocity - curBackVelocity;
        telemetry.addData("TUNING MOTOR (GP1 A)", tuningBack ? "backShooter" : "frontShooter");
        telemetry.addData("D-PAD L/R MODE (GP1 RB)", tuningKs ? "kS (Static Volts)" : "kV (Velocity)");
        telemetry.addData("Battery Voltage", "%.2f V", voltageSensor.getVoltage());
        telemetry.addLine("--------------------------");
        telemetry.addData("Front Target / Current", "%.1f / %.2f (Err: %.2f)", curTargetVelocity, curVelocity, error);
        telemetry.addData("Front Gains", "kS=%.3f | kV=%.4f | kP=%.4f", frontKs, frontKv, frontKp);
        telemetry.addLine("--------------------------");
        telemetry.addData("Back Target / Current", "%.1f / %.2f (Err: %.2f)", curBackTargetVelocity, curBackVelocity, backError);
        telemetry.addData("Back Gains", "kS=%.3f | kV=%.4f | kP=%.4f", backKs, backKv, backKp);
        telemetry.addLine("--------------------------");
        telemetry.addData("Step Size (GP1 B)", "%.4f", stepSizes[stepIndex]);
        telemetry.addData("Target Velocity Step (GP2 B)", "%.1f (GP2 Bumpers +/-)", VelocitystepSizes[VelocitystepIndexstepIndex]);
    }
}