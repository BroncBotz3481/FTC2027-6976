package org.firstinspires.ftc.teamcode;
import com.danpeled.msftc.GlobalTelemetry;
import com.danpeled.msftc.dashboard.TunableNumber;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;
@TeleOp
public class Team6976TeleOp2027 extends OpMode {
    Team6976HM2027 robot = new Team6976HM2027();
    TunableNumber turretPose = new TunableNumber(this, "TurretPose", 0);
    private double addedPower = 400;
    int index = 0;
    double low = 20;
    double mid = 30;
    double high = 130;
    private double addedBackPower = 400;
    double backLow = 20;
    double backMid = 50;
    double backHigh = 130;
    DriveTrainSubsystem drivetrain = new DriveTrainSubsystem(robot);
    private double[] speed = {low + addedPower, mid + addedPower, high + addedPower};
    private double[] backSpeed = {backLow +addedBackPower, backMid + addedBackPower, backHigh + addedBackPower};
    ElapsedTime burstTransferTimer = new ElapsedTime();
    boolean cornerShooting = false;
    double F = 0;
// back shooter
    TunableNumber kPB = new TunableNumber(this, "PB", 13);
    TunableNumber kSB = new TunableNumber(this, "SB", 11);
    //front
    TunableNumber kP = new TunableNumber(this, "P", 30); // P value in PIDF
    TunableNumber kS = new TunableNumber(this, "S", 18); // F value in PIDF
    TunableNumber CornerkPB = new TunableNumber(this, "CornerPF", 9);
    TunableNumber CornerkSB = new TunableNumber(this, "CornerSF", 15.1);
    TunableNumber CornerkP = new TunableNumber(this, "CornerPB", 9); // P value in PIDF
    TunableNumber CornerkS = new TunableNumber(this, "CornerSB", 15.1); // F value in PIDF
    double P = 0;
    double[] stepSizes = {10, 1, 0.1, 0.01, 0.001, 0.0001};
    double[] VelocitystepSizes = {1000, 100, 100, 10, 0.001, 0.0001};
    int stepIndex = 1;
    int VelocitystepIndexstepIndex = 1;
    double isNeg = 1;
    boolean fieldCentric = false;
    boolean flowerBarIsLowered = false;
    @Override
    public void init() {
        robot.Map(hardwareMap);
        telemetry.addLine("Init Complete");
        double p = 20;
        double ks = 18.90;
        telemetry.update();
        GlobalTelemetry.init(telemetry);
        robot.DriveRightFront.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        robot.DriveRightFront.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        robot.DriveLeftBack.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        robot.DriveLeftBack.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        robot.DriveRightBack.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        robot.DriveRightBack.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        robot.DriveLeftFront.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        robot.DriveLeftFront.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        // Apply normal shooting PIDF and center turret at startup
        robot.TurretServo.setPosition(0.58);

    }
    @Override
    public void loop() {

        robot.backShooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(kPB.getValueAsDouble(), 0, 0, kSB.getValueAsDouble()));
        robot.frontShooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(kP.getValueAsDouble(), 0, 0, kS.getValueAsDouble()));

        boolean speedslow = gamepad1.right_bumper;
        double mag = speedslow ? 0.5 : 1.0;
        double turretPosition = 0.58;
        double currentTurretPositon = robot.TurretServo.getPosition();
        // Corner Shooting Toggle & PIDF Switch
        if (gamepad2.xWasPressed()) {
            if (!cornerShooting) {
                cornerShooting = true;
                index = 1; // Maps to 'high' preset - now med
                robot.backShooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                        new PIDFCoefficients(CornerkPB.getValueAsDouble(), 0, 0, CornerkSB.getValueAsDouble()));
                robot.frontShooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                        new PIDFCoefficients(CornerkP.getValueAsDouble(), 0, 0, CornerkS.getValueAsDouble()));
            } else {
                cornerShooting = false;
                index = 1; // Maps to 'low' preset - now med
                robot.backShooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                        new PIDFCoefficients(kPB.getValueAsDouble(), 0, 0, kSB.getValueAsDouble()));
                robot.frontShooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                        new PIDFCoefficients(kP.getValueAsDouble(), 0, 0, kS.getValueAsDouble()));
                robot.TurretServo.setPosition(turretPosition); // Face forward immediately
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
        telemetry(fieldCentric, mag);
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
        if (gamepad2.aWasPressed()) {
            burstTransferTimer.reset();
        } else {
            robot.TransferMotor.setPower(0);

            if (burstTransferTimer.seconds() < 0.1) {
                robot.TransferMotor.setPower(-1);
            }
        }
        if (burstTransferTimer.seconds() < 0.1) {
            robot.TransferMotor.setPower(-1);
        }
        if (gamepad2.bWasPressed()) {
            robot.IntakeMotor.setPower(1);
            burstTransferTimer.reset();
            if (burstTransferTimer.seconds() < 1) {
                robot.TransferMotor.setPower(1);
            }
        }
        if (gamepad2.left_trigger_pressed) {
            robot.IntakeMotor.setPower(-1);
            robot.TransferMotor.setPower(0);
        }
        if (gamepad2.leftBumperWasPressed()) {
            robot.IntakeMotor.setPower(0);
            robot.TransferMotor.setPower(0);
        }
        if (gamepad2.right_trigger_pressed) {
            robot.frontShooter.setVelocity(speed[index] + addedPower);
            robot.backShooter.setVelocity(-backSpeed[index] - addedBackPower);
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
    }
    public void telemetry(boolean fieldCentric, double driveSpeed) {
        double targetSpeed = speed[index] + addedPower;
        double backTargetSpeed = -backSpeed[index] - addedBackPower;
        // ==========================================
        // TEAM HEADER
        // ==========================================
        telemetry.addLine("================================");
        telemetry.addLine(" TEAM 6976 | TELEOP");
        telemetry.addLine("================================");
        // ==========================================
        // GAMEPAD 1 - DRIVER CONTROLS
        // ==========================================
        telemetry.addLine("");
        telemetry.addLine("========== GAMEPAD 1 ==========");
        telemetry.addLine(" DRIVER");
        telemetry.addLine("--------------------------------");
        telemetry.addLine("[LEFT STICK] Drive / Strafe");
        telemetry.addLine("[RIGHT STICK] Rotate");
        telemetry.addLine("[L3 + R3] Toggle Field Centric");
        telemetry.addLine("[RB] Slow Mode (50%)");
        telemetry.addLine("[OPTIONS] Reset IMU Heading");
        telemetry.addLine("[DPAD UP] Drive Forward");
        telemetry.addLine("[DPAD DOWN] Drive Backward");
        telemetry.addLine("[DPAD LEFT] Strafe Left");
        telemetry.addLine("[DPAD RIGHT] Strafe Right");
        telemetry.addLine("[Y] Shooter Offset +50");
        telemetry.addLine("[A] Shooter Offset -50");
        telemetry.addLine("--------------------------------");
        telemetry.addData("Drive Mode", fieldCentric ? "FIELD CENTRIC" : "ROBOT CENTRIC");
        telemetry.addData("Drive Speed", "%.0f%%", driveSpeed * 100);
        telemetry.addData("Shooter Offset", "%.0f TPS", addedPower);
        // ==========================================
        // GAMEPAD 2 - OPERATOR CONTROLS
        // ==========================================
        telemetry.addLine("");
        telemetry.addLine("========== GAMEPAD 2 ==========");
        telemetry.addLine(" OPERATOR");
        telemetry.addLine("--------------------------------");
        telemetry.addLine("[X] Low Shooter Preset");
        telemetry.addLine("[Y] Toggle Corner Shooting");
        telemetry.addLine("[B] High Shooter Preset");
        telemetry.addLine("[RT] Shoot");
        telemetry.addLine("[LT] Intake");
        telemetry.addLine("[LB] Outtake");
        telemetry.addLine("[DPAD UP] Turret Center (Normal)");
        telemetry.addLine("[DPAD DOWN] Turret Center (Normal)");
        telemetry.addLine("[DPAD LEFT] Turret Left (Corner)");
        telemetry.addLine("[DPAD RIGHT] Turret Right (Corner)");
        telemetry.addLine("--------------------------------");
        telemetry.addData("Selected Preset",
                index == 0 ? "LOW" :
                        index == 1 ? "MID" : "HIGH");
        telemetry.addData("Shoot",
                gamepad2.right_trigger >= 0.5 ? "ACTIVE" : "OFF");
        telemetry.addData("Intake",
                gamepad2.left_trigger >= 0.5 ? "ACTIVE" : "OFF");
        telemetry.addData("Outtake",
                gamepad2.left_bumper ? "ACTIVE" : "OFF");
// ==========================================
// SHOOTER STATUS
// ==========================================
        telemetry.addLine("");
        telemetry.addLine("========== SHOOTER STATUS ==========");
        telemetry.addData("Shooting Mode : ",
                cornerShooting);
        telemetry.addData("Target Velocity",
                "%.1f TPS", targetSpeed);
        telemetry.addData("Front Velocity",
                "%.1f TPS", robot.frontShooter.getVelocity());
        telemetry.addData("Back Velocity",
                "%.1f TPS", robot.backShooter.getVelocity());
        telemetry.addData("Front Velocity Error",
                "%.1f TPS",
                targetSpeed - robot.frontShooter.getVelocity());
        telemetry.addData("Back Velocity Error",
                "%.1f TPS",
                backTargetSpeed - robot.backShooter.getVelocity());
// ==========================================
// TURRET STATUS
// ==========================================
        telemetry.addLine("");
        telemetry.addLine("========== TURRET STATUS ==========");
        telemetry.addData("Current Position",
                "%.3f", robot.TurretServo.getPosition());
        telemetry.addData("Tunable Position",
                "%.3f", turretPose.getValueAsDouble());
// ==========================================
// DRIVETRAIN STATUS
// ==========================================
        telemetry.addLine("");
        telemetry.addLine("========== DRIVETRAIN ==========");
        telemetry.addData("Front Left",
                robot.DriveLeftFront.getCurrentPosition());
        telemetry.addData("Front Right",
                robot.DriveRightFront.getCurrentPosition());
        telemetry.addData("Back Left",
                robot.DriveLeftBack.getCurrentPosition());
        telemetry.addData("Back Right",
                robot.DriveRightBack.getCurrentPosition());
        telemetry.addLine("================================");
        telemetry.update();
    }
}