package org.firstinspires.ftc.teamcode;

/**
 * Shared constants for Team 6976's 2027 robot code.
 *
 * Keep hardware-independent tuning values and commonly reused setpoints here.
 * Values that are actively tuned at runtime (such as TunableNumber instances)
 * should still be created by the OpMode/subsystem, using these defaults.
 */
public final class Constants {

    // Prevent instantiation.
    private Constants() {
    }

    public static final class Shooter {
        private Shooter() {
        }

        // Base velocity presets (TPS), before applying the adjustable offset.
        public static final double FRONT_LOW_TPS = 450.0;
        public static final double FRONT_HIGH_TPS = 620.0;
        public static final double BACK_LOW_TPS = 450.0;
        public static final double BACK_HIGH_TPS = 620.0;

        // Initial adjustable shooter velocity offset.
        public static final double DEFAULT_VELOCITY_OFFSET_TPS = 500.0;
        public static final double VELOCITY_OFFSET_STEP_TPS = 10.0;

        // Expected resulting targets with the default offset.
        public static final double NORMAL_TARGET_TPS = 950.0;
        public static final double CORNER_TARGET_TPS = 1120.0;

        // Voltage-compensated feedforward/P controller defaults.
        public static final double FRONT_KS_VOLTS = 1.7;
        public static final double FRONT_KV_VOLTS_PER_TPS = 0.0035;
        public static final double FRONT_KP_VOLTS_PER_TPS = 0.02;

        public static final double BACK_KS_VOLTS = 0.84;
        public static final double BACK_KV_VOLTS_PER_TPS = 0.0048;
        public static final double BACK_KP_VOLTS_PER_TPS = 0.02;

        public static final double FALLBACK_BATTERY_VOLTS = 12.0;
        public static final double MIN_MOTOR_POWER = 0.0;
        public static final double MAX_MOTOR_POWER = 1.0;
    }

    public static final class Drive {
        private Drive() {
        }

        public static final double NORMAL_SPEED_MULTIPLIER = 1.0;
        public static final double SLOW_SPEED_MULTIPLIER = 0.5;
    }

    public static final class Turret {
        private Turret() {
        }

        public static final double CENTER_POSITION = 0.58;
        public static final double CORNER_RIGHT_POSITION = 0.52;
        public static final double CORNER_LEFT_POSITION = 0.6425;
    }

    public static final class Intake {
        private Intake() {
        }

        public static final double INTAKE_IN_POWER = 1.0;
        public static final double INTAKE_OUT_POWER = -1.0;
        public static final double STOP_POWER = 0.0;

        // Transfer motor timing and powers.
        public static final double BURST_REVERSE_DURATION_SECONDS = 0.1;
        public static final double TRANSFER_FORWARD_DURATION_SECONDS = 1.0;
        public static final double TRANSFER_REVERSE_POWER = -1.0;
        public static final double TRANSFER_FORWARD_POWER = 1.0;
        public static final double TRANSFER_STOP_POWER = 0.0;
    }

    public static final class FlowerBar {
        private FlowerBar() {
        }

        public static final double LOWERED_LEFT_POSITION = 1.0;
        public static final double LOWERED_RIGHT_POSITION = 0.0;
        public static final double RAISED_LEFT_POSITION = 0.0;
        public static final double RAISED_RIGHT_POSITION = 1.0;
    }

    public static final class Telemetry {
        private Telemetry() {
        }

        public static final String TEAM_HEADER = "TEAM 6976 | TELEOP";
        public static final String VOLTAGE_FORMAT = "%.2f V";
        public static final String PERCENT_FORMAT = "%.0f%%";
        public static final String TPS_FORMAT = "%.0f TPS";
        public static final String VELOCITY_FORMAT = "%.1f / %.1f TPS";
        public static final String ERROR_FORMAT = "%.1f TPS";
        public static final String SERVO_POSITION_FORMAT = "%.3f";
    }
}
