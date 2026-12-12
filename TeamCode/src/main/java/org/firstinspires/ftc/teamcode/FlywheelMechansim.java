package org.firstinspires.ftc.teamcode;

import android.health.connect.datatypes.units.Velocity;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

@TeleOp
public class FlywheelMechansim extends OpMode {
    Team6976HM2027 robot = new Team6976HM2027();
    public double highVelocity = 520;
    public double lowVelocity = 490;

    public double curTargetVelocity = highVelocity;

    double F = 0;
    double P = 0;
    double[] stepSizes = {10, 1, 0.1, 0.01, 0.001, 0.0001};
    double[] VelocitystepSizes = {1000, 100, 100, 10, 0.001, 0.0001};
    int stepIndex = 1;
    int VelocitystepIndexstepIndex = 1;
    double isNeg = 1;
    double turretPosition = 0.58;
    @Override
    public void init() {
        robot.Map(hardwareMap);
        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(P, 0, 0, F);
        robot.frontShooter.setPIDFCoefficients(DcMotorEx.RunMode.RUN_USING_ENCODER, pidfCoefficients);
        robot.backShooter.setPIDFCoefficients(DcMotorEx.RunMode.RUN_USING_ENCODER, pidfCoefficients);
        telemetry.addLine("Init Complete");
    }

    @Override
    public void loop() {
        // WasPressed executes the code once and not again until you release and press again
        if (gamepad1.yWasPressed()) {
            if (curTargetVelocity == highVelocity) {
                curTargetVelocity = lowVelocity;
            } else {
                curTargetVelocity = highVelocity;
            }
        }

        // Gamepad 2: Adjust target velocity
        if (gamepad2.dpadUpWasPressed()) {
            curTargetVelocity += VelocitystepSizes[VelocitystepIndexstepIndex];
        }

        if (gamepad2.dpadDownWasPressed()) {
            curTargetVelocity -= VelocitystepSizes[VelocitystepIndexstepIndex];
        }

// Gamepad 2: Change velocity step size
        if (gamepad2.bWasPressed()) {
            VelocitystepIndexstepIndex =
                    (VelocitystepIndexstepIndex + 1) % VelocitystepSizes.length;
        }

        if (gamepad1.bWasPressed()) {
            stepIndex = (stepIndex + 1) % stepSizes.length;
        }
        if (gamepad1.dpadLeftWasPressed()) {
            F -= stepSizes[stepIndex];
        }
        if (gamepad1.dpadRightWasPressed()) {
            F += stepSizes[stepIndex];
        }
        if (gamepad1.dpadDownWasPressed()) {
            P -= stepSizes[stepIndex];
        }
        if (gamepad1.dpadUpWasPressed()) {
            P += stepSizes[stepIndex];
        }

        if (gamepad1.x) {
            robot.TransferMotor.setPower(-0.8 * isNeg);
        } else{
            robot.TransferMotor.setPower(0);
        }
        if (gamepad1.left_trigger_pressed){
            robot.IntakeMotor.setPower(-1 * isNeg);
        } if (gamepad1.leftBumperWasPressed()){
            robot.IntakeMotor.setPower(0 * isNeg);
        }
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
//        if (gamepad2.a){
//            robot.TransferLeft.setPower(1 * isNeg);
//            robot.TransferRight.setPower(-1 * isNeg);
//        }else {
//            robot.TransferLeft.setPower(0);
//            robot.TransferRight.setPower(0);
//        }

        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(P, 0, 0, F);
        PIDFCoefficients backpidfCoefficients = new PIDFCoefficients(P, 0, 0, F );
        robot.frontShooter.setPIDFCoefficients(DcMotorEx.RunMode.RUN_USING_ENCODER, pidfCoefficients);
        robot.backShooter.setPIDFCoefficients(DcMotorEx.RunMode.RUN_USING_ENCODER, backpidfCoefficients);
        robot.frontShooter.setVelocity(curTargetVelocity);
        robot.backShooter.setVelocity(-curTargetVelocity);

        double curVelocity = robot.frontShooter.getVelocity();
        double error = curTargetVelocity - curVelocity;


        telemetry.addData("Target Velocity", curTargetVelocity);
        telemetry.addData("Current Velocity", "%.2f", curVelocity);
        telemetry.addData("Error", "%.2f", error);
        telemetry.addLine("--------------------------");
        telemetry.addData("Tuning P", "%.4f (Dpad U/D)",P);
        telemetry.addData("Tuning F", "%.4f (Dpad L/R)",F);
        telemetry.addData("Step Size", "%.4f (B button) ", stepSizes[stepIndex]);
        telemetry.addLine("--------------------------");
        telemetry.addData("Target Velocity Step", "%.4f",
                VelocitystepSizes[VelocitystepIndexstepIndex]);
        telemetry.addData("Target Velocity Controls", "Gamepad 2 Dpad U/D");
        telemetry.addData("Velocity Step Controls", "Gamepad 2 B");


    }
}