package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.util.Range;

public class MainState {
    public static class Shooter {
        private static double theta = 0.0;
        private static double phi = 0.0;
        private static double alpha = 0.4;
        private static double omega = 0.4;

        public static double getTheta() {
            return theta;
        }

        public static double getOmega() {
            return omega * MainConfig.Shooter.Flywheel.maxVelocity;
        }

        public static double getPhi() {
            return phi;
        }

        public static double getAlpha() {
            return alpha;
        }

        public static void updateAlpha(double delta) {
            alpha = Range.clip(alpha + delta, 0.0, 1.0);
        }

        public static void updatePhi(double delta) {
            phi = Range.clip(phi + delta, 0.0, 1.0);
        }
    }
}
