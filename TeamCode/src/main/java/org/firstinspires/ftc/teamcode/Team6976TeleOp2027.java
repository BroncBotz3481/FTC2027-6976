package org.firstinspires.ftc.teamcode;

import com.danpeled.msftc.GlobalTelemetry;
import com.danpeled.msftc.dashboard.TunableNumber;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Commands.DriveTrainSubsystem;

@TeleOp
public class Team6976TeleOp2027 extends OpMode {
    Team6976HM2027 robot = new Team6976HM2027();
    VoltageSensor voltageSensor;
    TunableNumber turretPose = new TunableNumber(this, "TurretPose", 0);

    private double addedPower =
            Constants.Shooter.DEFAULT_VELOCITY_OFFSET_TPS;

    int index = 0;

    double low = Constants.Shooter.FRONT_LOW_TPS;
    double high = Constants.Shooter.FRONT_HIGH_TPS;
    double backLow = Constants.Shooter.BACK_LOW_TPS;
    double backHigh = Constants.Shooter.BACK_HIGH_TPS;

    DriveTrainSubsystem drivetrain = new DriveTrainSubsystem(robot);

    private double[] speed = {low, high};
    private double[] backSpeed = {backLow, backHigh};

    ElapsedTime burstTransferTimer = new ElapsedTime();
    boolean cornerShooting = false;

    // Front Shooter
    TunableNumber frontKs = new TunableNumber(
            this, "Front_kS_Volts",
            Constants.Shooter.FRONT_KS_VOLTS);
    TunableNumber frontKv = new TunableNumber(
            this, "Front_kV_VoltsPerTPS",
            Constants.Shooter.FRONT_KV_VOLTS_PER_TPS);
    TunableNumber frontKp = new TunableNumber(
            this, "Front_kP_VoltsPerTPS",
            Constants.Shooter.FRONT_KP_VOLTS_PER_TPS);

    // Back Shooter
    TunableNumber backKs = new TunableNumber(
            this, "Back_kS_Volts",
            Constants.Shooter.BACK_KS_VOLTS);
    TunableNumber backKv = new TunableNumber(
            this, "Back_kV_VoltsPerTPS",
            Constants.Shooter.BACK_KV_VOLTS_PER_TPS);
    TunableNumber backKp = new TunableNumber(
            this, "Back_kP_VoltsPerTPS",
            Constants.Shooter.BACK_KP_VOLTS_PER_TPS);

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

        // Voltage-compensated kS + kV + kP loop control exact motor voltage.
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

        robot.TurretServo.setPosition(Constants.Turret.CENTER_POSITION);

        telemetry.addLine("Init Complete");
        telemetry.update();
        GlobalTelemetry.init(telemetry);
    }

    private void runShooterVoltageCompensated(
            double frontTargetTPS, double backTargetTPS) {

        double batteryVolts = voltageSensor.getVoltage();
        if (batteryVolts <= 0) {
            batteryVolts = Constants.Shooter.FALLBACK_BATTERY_VOLTS;
        }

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

        // Clamp motor power between the configured minimum and maximum.
        robot.frontShooter.setPower(Math.max(
                Constants.Shooter.MIN_MOTOR_POWER,
                Math.min(Constants.Shooter.MAX_MOTOR_POWER,
                        frontVolts / batteryVolts)));

        robot.backShooter.setPower(Math.max(
                Constants.Shooter.MIN_MOTOR_POWER,
                Math.min(Constants.Shooter.MAX_MOTOR_POWER,
                        backVolts / batteryVolts)));
    }

    @Override
    public void loop() {
        boolean speedslow = gamepad1.right_bumper;
        double mag = speedslow
                ? Constants.Drive.SLOW_SPEED_MULTIPLIER
                : Constants.Drive.NORMAL_SPEED_MULTIPLIER;

        double turretPosition = Constants.Turret.CENTER_POSITION;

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
            robot.imu.resetYaw();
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
            addedPower += Constants.Shooter.VELOCITY_OFFSET_STEP_TPS;
        }

        if (gamepad1.aWasPressed()) {
            addedPower -= Constants.Shooter.VELOCITY_OFFSET_STEP_TPS;
        }

        // Transfer & Intake controls
        if (gamepad2.aWasPressed()) {
            burstTransferTimer.reset();
        }

        if (burstTransferTimer.seconds()
                < Constants.Intake.BURST_REVERSE_DURATION_SECONDS) {
            robot.TransferMotor.setPower(
                    Constants.Intake.TRANSFER_REVERSE_POWER);
        } else {
            robot.TransferMotor.setPower(
                    Constants.Intake.TRANSFER_STOP_POWER);
        }

        if (gamepad2.bWasPressed()) {
            robot.IntakeMotor.setPower(
                    Constants.Intake.INTAKE_IN_POWER);
            burstTransferTimer.reset();

            if (burstTransferTimer.seconds()
                    < Constants.Intake.TRANSFER_FORWARD_DURATION_SECONDS) {
                robot.TransferMotor.setPower(
                        Constants.Intake.TRANSFER_FORWARD_POWER);
            }
        }

        if (gamepad2.left_trigger_pressed) {
            robot.IntakeMotor.setPower(
                    Constants.Intake.INTAKE_OUT_POWER);
            robot.TransferMotor.setPower(
                    Constants.Intake.TRANSFER_STOP_POWER);
        }

        if (gamepad2.leftBumperWasPressed()) {
            robot.IntakeMotor.setPower(Constants.Intake.STOP_POWER);
            robot.TransferMotor.setPower(
                    Constants.Intake.TRANSFER_STOP_POWER);
        }

        double targetSpeed = speed[index] + addedPower;
        double backTargetSpeed = backSpeed[index] + addedPower;

        if (gamepad2.right_trigger_pressed) {
            runShooterVoltageCompensated(targetSpeed, backTargetSpeed);
        } else {
            robot.frontShooter.setPower(Constants.Shooter.MIN_MOTOR_POWER);
            robot.backShooter.setPower(Constants.Shooter.MIN_MOTOR_POWER);
        }

        if (gamepad2.dpadUpWasPressed() && !cornerShooting) {
            robot.TurretServo.setPosition(turretPosition);
        }

        if (gamepad2.dpadRightWasPressed() && cornerShooting) {
            robot.TurretServo.setPosition(
                    Constants.Turret.CORNER_RIGHT_POSITION);
        }

        if (gamepad2.dpadDownWasPressed() && !cornerShooting) {
            robot.TurretServo.setPosition(turretPosition);
        }

        if (gamepad2.dpadLeftWasPressed() && cornerShooting) {
            robot.TurretServo.setPosition(
                    Constants.Turret.CORNER_LEFT_POSITION);
        }

        if (gamepad1.leftTriggerWasPressed()) {
            robot.LeftFlowerBarServo.setPosition(
                    Constants.FlowerBar.LOWERED_LEFT_POSITION);
            robot.RightFlowerBarServo.setPosition(
                    Constants.FlowerBar.LOWERED_RIGHT_POSITION);
        }

        if (gamepad1.leftBumperWasPressed()) {
            robot.LeftFlowerBarServo.setPosition(
                    Constants.FlowerBar.RAISED_LEFT_POSITION);
            robot.RightFlowerBarServo.setPosition(
                    Constants.FlowerBar.RAISED_RIGHT_POSITION);
        }

        telemetry(fieldCentric, mag, targetSpeed, backTargetSpeed);
    }

    public void telemetry(
            boolean fieldCentric,
            double driveSpeed,
            double targetSpeed,
            double backTargetSpeed) {

        double frontVel = robot.frontShooter.getVelocity();
        double backVel = robot.backShooter.getVelocity();

        // ==========================================
        // TEAM HEADER
        // ==========================================
        telemetry.addLine("================================");
        telemetry.addLine("         " + Constants.Telemetry.TEAM_HEADER);
        telemetry.addLine("================================");
        telemetry.addData(
                "Battery Voltage",
                Constants.Telemetry.VOLTAGE_FORMAT,
                voltageSensor.getVoltage());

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
        telemetry.addData(
                "Drive Mode",
                fieldCentric ? "FIELD CENTRIC" : "ROBOT CENTRIC");
        telemetry.addData(
                "Drive Speed",
                Constants.Telemetry.PERCENT_FORMAT,
                driveSpeed * 100);
        telemetry.addData(
                "Shooter Offset",
                Constants.Telemetry.TPS_FORMAT,
                addedPower);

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
        telemetry.addData(
                "Selected Preset",
                index == 0 ? "NORMAL (LOW)" : "CORNER (HIGH)");
        telemetry.addData(
                "Shoot",
                gamepad2.right_trigger >= 0.5 ? "ACTIVE" : "OFF");
        telemetry.addData(
                "Intake",
                gamepad2.left_trigger >= 0.5 ? "ACTIVE" : "OFF");

        // ==========================================
        // SHOOTER STATUS
        // ==========================================
        telemetry.addLine("");
        telemetry.addLine("========== SHOOTER STATUS ==========");
        telemetry.addData("Corner Mode", cornerShooting);
        telemetry.addData(
                "Front Target / Actual",
                Constants.Telemetry.VELOCITY_FORMAT,
                targetSpeed,
                frontVel);
        telemetry.addData(
                "Front Error",
                Constants.Telemetry.ERROR_FORMAT,
                targetSpeed - frontVel);
        telemetry.addData(
                "Back Target / Actual",
                Constants.Telemetry.VELOCITY_FORMAT,
                backTargetSpeed,
                backVel);
        telemetry.addData(
                "Back Error",
                Constants.Telemetry.ERROR_FORMAT,
                backTargetSpeed - backVel);

        // ==========================================
        // TURRET STATUS
        // ==========================================
        telemetry.addLine("");
        telemetry.addLine("========== TURRET STATUS ==========");
        telemetry.addData(
                "Current Position",
                Constants.Telemetry.SERVO_POSITION_FORMAT,
                robot.TurretServo.getPosition());
        telemetry.addData(
                "Tunable Position",
                Constants.Telemetry.SERVO_POSITION_FORMAT,
                turretPose.getValueAsDouble());
        telemetry.addLine("================================");
        telemetry.update();
    }
}
