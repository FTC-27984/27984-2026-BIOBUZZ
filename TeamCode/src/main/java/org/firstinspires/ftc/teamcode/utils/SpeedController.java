package org.firstinspires.ftc.teamcode.utils;

/**
 * Velocity controller: feedforward (kF, kS) plus PID, with battery-voltage compensation.
 * Velocity is in whatever units the caller measures (encoder ticks/s for the shooter);
 * the output is motor power.
 *
 * Unlike rebuilding a controller every loop, this keeps its integral and previous
 * measurement between calls, so kI and kD actually work, while the gains themselves
 * can be rewritten every loop (e.g. from live-tuned Panels values).
 */
public class SpeedController {

    /** Tunable values. Safe to rewrite at any time; the controller's state is kept. */
    public static class Gains {
        public double kP, kI, kD;
        /** Feedforward power per unit of target velocity, at nominal voltage. */
        public double kF;
        /** Power to overcome static friction, applied in the direction of the target. */
        public double kS;
        /** Largest power the integral term may contribute, so it can't wind up. */
        public double maxIntegralPower = 0.2;
        /** Low-pass on the measured velocity: 0 = unfiltered, closer to 1 = smoother but laggier. */
        public double velocityAlpha = 0.0;
    }

    public final Gains gains = new Gains();

    private double integral;
    private double filteredVel;
    private long lastTimeNs = -1;

    /**
     * @param target       desired velocity
     * @param measured     measured velocity
     * @param voltageScale nominal voltage / battery voltage (1.0 for no compensation)
     * @param minPower     lowest power to output (0 to never drive the motor backwards)
     * @param maxPower     highest power to output
     * @return motor power, clamped to [minPower, maxPower]
     */
    public double calculate(double target, double measured, double voltageScale,
                            double minPower, double maxPower) {
        long nowNs = System.nanoTime();
        double alpha = clamp(gains.velocityAlpha, 0, 0.99);

        if (lastTimeNs < 0) {
            // First call after a reset: no dt yet, so no I or D this loop.
            lastTimeNs = nowNs;
            filteredVel = measured;
            return clamp(feedforward(target) * voltageScale, minPower, maxPower);
        }

        double dt = (nowNs - lastTimeNs) * 1e-9;
        lastTimeNs = nowNs;

        double previousVel = filteredVel;
        filteredVel = alpha * filteredVel + (1 - alpha) * measured;
        double error = target - filteredVel;
        // Derivative on measurement, so changing the target doesn't kick the output.
        double derivative = dt > 0 ? -(filteredVel - previousVel) / dt : 0.0;

        double unintegrated = feedforward(target) + gains.kP * error + gains.kD * derivative;

        if (gains.kI != 0 && dt > 0) {
            double candidate = integral + error * dt;
            double candidateOutput = (unintegrated + gains.kI * candidate) * voltageScale;
            // Anti-windup: don't keep integrating in a direction the motor can't follow.
            boolean pushingPastMax = candidateOutput > maxPower && error * gains.kI > 0;
            boolean pushingPastMin = candidateOutput < minPower && error * gains.kI < 0;
            if (!pushingPastMax && !pushingPastMin) {
                double limit = Math.abs(gains.maxIntegralPower / gains.kI);
                integral = clamp(candidate, -limit, limit);
            }
        } else if (gains.kI == 0) {
            integral = 0;
        }

        double output = unintegrated + gains.kI * integral;
        return clamp(output * voltageScale, minPower, maxPower);
    }

    /** Measured velocity after filtering, as the controller last saw it. */
    public double getFilteredVelocity() {
        return filteredVel;
    }

    /** Clears the integral and filter. Call when the motor is turned off. */
    public void reset() {
        integral = 0;
        filteredVel = 0;
        lastTimeNs = -1;
    }

    private double feedforward(double target) {
        double staticTerm = target == 0 ? 0.0 : Math.copySign(gains.kS, target);
        return gains.kF * target + staticTerm;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
