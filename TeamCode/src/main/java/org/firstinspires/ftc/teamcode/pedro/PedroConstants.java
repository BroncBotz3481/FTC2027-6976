package org.firstinspires.ftc.teamcode.pedro;
import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
public class PedroConstants {
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("DriveLeftFront");
        c.frontRightName.set("DriveRightFront");
        c.backLeftName.set("DriveLeftBack");
        c.backRightName.set("DriveRightBack");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.manualBrakeMode.set(true);
    });
    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_SWINGARM_POD);
        c.xPodOffset.set(-0.777);
        c.yPodOffset.set(0.544);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward =
                        Controller.proportional(0.29781730772347376);
                Controller secondaryTranslationalForward =
                        Controller.proportional(0.11003553737879981);
                Controller primaryTranslationalLateral =
                        Controller.proportional(0.544999840381486);
                Controller secondaryTranslationalLateral =
                        Controller.proportional(0.2013628783570197);
                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).
                        put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).
                        put(2.5, primaryTranslationalLateral));
                c.coast.set(Controller.proportionalFeedforward(0.019390327410856174));
                c.brake.set(Controller.proportionalFeedforward(0.01648177829922775));
                c.headingFeedback.set(Controller.proportional(1.9267901806999035));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.05227233373173254,
                        0.003945042917823501));
                c.linearBrakeCoefficients.set(Matrix.diag(0.08549057388687199,
                        0.057847085296459974));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0011317427667147202,
                        0.0016626125452856575));
                c.maxAchievableForwardVelocity.set(56.34685703669835);
                c.maxAchievableStrafeVelocity.set(42.68295396710404);
                c.naturalForwardDeceleration.set(36.81899876392979);
                c.naturalStrafeDeceleration.set(67.99424316558202);
            }
    );
    public static Follower create(HardwareMap h) {
// return new Follower(Drivetrain, Localizer, Foresight);
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
}