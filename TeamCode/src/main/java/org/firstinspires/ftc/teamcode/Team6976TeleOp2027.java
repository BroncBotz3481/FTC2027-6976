package org.firstinspires.ftc.teamcode;

import com.danpeled.msftc.GlobalTelemetry;
import com.danpeled.msftc.dashboard.TunableNumber;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

@TeleOp
public class Team6976TeleOp2027 extends OpMode {
    // Normal shooting target velocity : 950 | Corner : 1120
    Team6976HM2027 robot = new Team6976HM2027();
    VoltageSensor voltageSensor;
    TunableNumber turretPose = new TunableNumber(this, "TurretPose", 0);
    private double addedPower = 500;
    int index = 0;
    double low = 60;
    double high = 100;
    double backLow = 60;
    double backHigh = 100;
    DriveTrainSubsystem drivetrain = new DriveTrainSubsystem(robot);
    private double[] speed = {low, high};
    private double[] backSpeed = {backLow, backHigh};
    ElapsedTime burstTransferTimer = new ElapsedTime();
    boolean cornerShooting = false;

    // Front Shooter
    TunableNumber frontKs = new TunableNumber(this, "Front_kS_Volts", 1.7);
    TunableNumber frontKv = new TunableNumber(this, "Front_kV_VoltsPerTPS", 0.0035);
    TunableNumber frontKp = new TunableNumber(this, "Front_kP_VoltsPerTPS", 0.02);

    // Back Shooter
    TunableNumber backKs = new TunableNumber(this, "Back_kS_Volts", 0.84);
    TunableNumber backKv = new TunableNumber(this, "Back_kV_VoltsPerTPS", 0.0048);
    TunableNumber backKp = new TunableNumber(this, "Back_kP_VoltsPerTPS", 0.02);

    double isNeg = 1;
    boolean fieldCentric = false;
    boolean flowerBarIsLowered = false;

    @Override
    public void init() {
        robot.Map(hardwareMap);
        voltageSensor = hardwareMap.voltageSensor.iterator().next();

        for (LynxModule module : hardwareMap.getAll(LynxModule.class)) {
            module.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);
        }

        // voltage-compensated kS + kV + kP loop control exact motor voltage
        robot.frontShooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        robot.backShooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        robot.frontShooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        robot.backShooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        robot.DriveRightFront.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        robot.DriveRightFront.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        robot.DriveLeftBack.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        robot.DriveLeftBack.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        robot.DriveRightBack.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        robot.DriveRightBack.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        robot.DriveLeftFront.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        robot.DriveLeftFront.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        robot.TurretServo.setPosition(0.58);
        telemetry.addLine("Init Complete");
        telemetry.update();
        GlobalTelemetry.init(telemetry);
    }

    private void runShooterVoltageCompensated(double frontTargetTPS, double backTargetTPS) {
        double batteryVolts = voltageSensor.getVoltage();
        if (batteryVolts <= 0) batteryVolts = 12.0;

        double activeFrontKs = frontKs.getValueAsDouble();
        double activeFrontKv = frontKv.getValueAsDouble();
        double activeFrontKp = frontKp.getValueAsDouble();

        double activeBackKs = backKs.getValueAsDouble();
        double activeBackKv = backKv.getValueAsDouble();
        double activeBackKp = backKp.getValueAsDouble();

        // Front Shooter
        double frontActual = robot.frontShooter.getVelocity();
        double frontError = frontTargetTPS - frontActual;
        double frontVolts = (activeFrontKs * Math.signum(frontTargetTPS))
                + (activeFrontKv * frontTargetTPS)
                + (activeFrontKp * frontError);

        // Back Shooter
        double backActual = robot.backShooter.getVelocity();
        double backError = backTargetTPS - backActual;
        double backVolts = (activeBackKs * Math.signum(backTargetTPS))
                + (activeBackKv * backTargetTPS)
                + (activeBackKp * backError);

        // clamp between 0 and 1
        robot.frontShooter.setPower(Math.max(0.0, Math.min(1.0, frontVolts / batteryVolts)));
        robot.backShooter.setPower(Math.max(0.0, Math.min(1.0, backVolts / batteryVolts)));
    }

    @Override
    public void loop() {
        boolean speedslow = gamepad1.right_bumper;
        double mag = speedslow ? 0.5 : 1.0;
        double turretPosition = 0.58;


        if (gamepad2.xWasPressed()) {
            cornerShooting = !cornerShooting;
            index = cornerShooting ? 1 : 0;
            if (!cornerShooting) {
                robot.TurretServo.setPosition(turretPosition);
            }
        }

        if (gamepad1.left_stick_button && gamepad1.right_stick_button) {
            fieldCentric = !fieldCentric;
        }

        drivetrain.defaultCommand(
                fieldCentric,
                gamepad1.left_stick_y,
                gamepad1.left_stick_x,
                gamepad1.right_stick_x,
                mag
        );

        if (gamepad1.options) {
            robot.pinpoint.resetPosAndIMU();
        }
        if (gamepad1.dpad_up) {
            drivetrain.driveForward(mag);
        } else if (gamepad1.dpad_down) {
            drivetrain.driveBackward(mag);
        } else if (gamepad1.dpad_left) {
            drivetrain.driveLeft(mag);
        } else if (gamepad1.dpad_right) {
            drivetrain.driveRight(mag);
        }

        if (gamepad1.xWasPressed()) {
            addedPower += 10;
        }
        if (gamepad1.aWasPressed()) {
            addedPower -= 10;
        }

        // Transfer & Intake controls
        if (gamepad2.b) {

            robot.IntakeMotor.setPower(1);
            robot.TransferMotor.setPower(1);
        } else if (gamepad2.a) {
            robot.TransferMotor.setPower(-1);

            if (gamepad2.left_trigger > 0.5) {
                robot.IntakeMotor.setPower(-1);
            } else {
                robot.IntakeMotor.setPower(0);
            }

        } else if (gamepad2.left_trigger > 0.5) {

            robot.IntakeMotor.setPower(-1);

            if (gamepad2.a) {
                robot.TransferMotor.setPower(-1);
            } else {
                robot.TransferMotor.setPower(0);
            }
        } else {

            robot.IntakeMotor.setPower(0);
            robot.TransferMotor.setPower(0);
        }



        double backTargetSpeed = speed[index] + addedPower;
        double targetSpeed = (backSpeed[index] + addedPower) * 3.704;

        if (gamepad2.right_trigger_pressed) {
            runShooterVoltageCompensated(targetSpeed, backTargetSpeed);
        } else {
            robot.frontShooter.setPower(0);
            robot.backShooter.setPower(0);
        }

        if (gamepad2.dpadUpWasPressed() && !cornerShooting) {
            robot.TurretServo.setPosition(turretPosition);
        }
        if (gamepad2.dpadRightWasPressed() && cornerShooting) {
            robot.TurretServo.setPosition(0.52);
        }
        if (gamepad2.dpadDownWasPressed() && !cornerShooting) {
            robot.TurretServo.setPosition(turretPosition);
        }
        if (gamepad2.dpadLeftWasPressed() && cornerShooting) {
            robot.TurretServo.setPosition(0.6425);
        }


        if (gamepad1.leftTriggerWasPressed()) {
            robot.LeftFlowerBarServo.setPosition(1);
            robot.RightFlowerBarServo.setPosition(0);
        }
        if (gamepad1.leftBumperWasPressed()) {
            robot.LeftFlowerBarServo.setPosition(0);
            robot.RightFlowerBarServo.setPosition(1);
        }

        telemetry(fieldCentric, mag, targetSpeed, backTargetSpeed);
    }

    public void telemetry(boolean fieldCentric, double driveSpeed, double targetSpeed, double backTargetSpeed) {
        double frontVel = robot.frontShooter.getVelocity();
        double backVel = robot.backShooter.getVelocity();

        // ==========================================
        // TEAM HEADER
        // ==========================================
        telemetry.addLine("================================");
        telemetry.addLine("         TEAM 6976 | TELEOP");
        telemetry.addLine("================================");
        telemetry.addData("Battery Voltage", "%.2f V", voltageSensor.getVoltage());

        // ==========================================
        // GAMEPAD 1 - DRIVER CONTROLS
        // ==========================================
        telemetry.addLine("");
        telemetry.addLine("========== GAMEPAD 1 ==========");
        telemetry.addLine("            DRIVER");
        telemetry.addLine("--------------------------------");
        telemetry.addLine("[LEFT STICK]        Drive / Strafe");
        telemetry.addLine("[RIGHT STICK]       Rotate");
        telemetry.addLine("[L3 + R3]           Toggle Field Centric");
        telemetry.addLine("[RB]                Slow Mode (50%)");
        telemetry.addLine("[OPTIONS]           Reset IMU Heading");
        telemetry.addLine("[DPAD UP/DOWN/L/R]  Fine Drive");
        telemetry.addLine("[X]                 Shooter Offset +10");
        telemetry.addLine("[A]                 Shooter Offset -10");
        telemetry.addLine("--------------------------------");
        telemetry.addData("Drive Mode", fieldCentric ? "FIELD CENTRIC" : "ROBOT CENTRIC");
        telemetry.addData("Drive Speed", "%.0f%%", driveSpeed * 100);
        telemetry.addData("Shooter Offset", "%.0f TPS", addedPower);
// ==========================================
// GAMEPAD 2 - OPERATOR CONTROLS
// ==========================================
        telemetry.addLine("");
        telemetry.addLine("========== GAMEPAD 2 ==========");
        telemetry.addLine("           OPERATOR");
        telemetry.addLine("--------------------------------");
        telemetry.addLine("[X]         Toggle Corner Shooting");
        telemetry.addLine("[RT]        Shoot");
        telemetry.addLine("[LT]        Intake  |  [LB] Stop Intake");
        telemetry.addLine("[DPAD U/D]  Turret Center (Normal)");
        telemetry.addLine("[DPAD L/R]  Turret L/R (Corner)");
        telemetry.addLine("--------------------------------");
        telemetry.addData("Selected Preset", index == 0 ? "NORMAL (LOW)" : "CORNER (HIGH)");
        telemetry.addData("Shoot", gamepad2.right_trigger >= 0.5 ? "ACTIVE" : "OFF");
        telemetry.addData("Intake", gamepad2.left_trigger >= 0.5 ? "ACTIVE" : "OFF");
// ==========================================
// SHOOTER STATUS
// ==========================================
        telemetry.addLine("");
        telemetry.addLine("========== SHOOTER STATUS ==========");
        telemetry.addData("Corner Mode", cornerShooting);
        telemetry.addData("Front Target / Actual", "%.1f / %.1f TPS", targetSpeed, frontVel);
        telemetry.addData("Front Error", "%.1f TPS", targetSpeed - frontVel);
        telemetry.addData("Back Target / Actual", "%.1f / %.1f TPS", backTargetSpeed, backVel);
        telemetry.addData("Back Error", "%.1f TPS", backTargetSpeed - backVel);
// ==========================================
// TURRET STATUS
// ==========================================
        telemetry.addLine("");
        telemetry.addLine("========== TURRET STATUS ==========");
        telemetry.addData("Current Position", "%.3f", robot.TurretServo.getPosition());
        telemetry.addData("Tunable Position", "%.3f", turretPose.getValueAsDouble());
        telemetry.addLine("================================");
        telemetry.update();
    }
}