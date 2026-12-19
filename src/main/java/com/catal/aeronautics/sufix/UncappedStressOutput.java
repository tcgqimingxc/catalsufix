package com.catal.aeronautics.sufix;

/**
 * Pure stress-capacity formula used by the Mixin overwrite.
 *
 * <p>The original model stopped at the configured reference output and applied
 * a second, lower cap while a blacklisted block was attached. This version
 * keeps the same zero/resistance/rated-speed guards and linear scaling, but
 * does not clamp the requested capacity. Once the input structure spins above
 * the rated speed, output capacity therefore keeps growing with input speed and
 * resistance.</p>
 */
public final class UncappedStressOutput {
    private static final float MIN_SPEED_RPM = 1.0E-3F;

    private UncappedStressOutput() {
    }

    /**
     * @param speedRpm              measured physical input speed
     * @param resistance            selected resistance value
     * @param maxResistance         maximum selectable resistance
     * @param ratedOutputSpeedRpm   configured rated output speed (reference point)
     * @param referenceStressOutput configured reference output at rated speed and maximum resistance
     */
    public static float calculateCapacity(float speedRpm, int resistance, int maxResistance,
                                          float ratedOutputSpeedRpm, float referenceStressOutput) {
        float speedMagnitude = Math.abs(speedRpm);
        if (!Float.isFinite(speedMagnitude) || speedMagnitude <= MIN_SPEED_RPM
                || !Float.isFinite(ratedOutputSpeedRpm) || ratedOutputSpeedRpm <= 0.0F
                || !Float.isFinite(referenceStressOutput) || referenceStressOutput <= 0.0F) {
            return 0.0F;
        }

        int boundedMaxResistance = Math.max(1, maxResistance);
        int boundedResistance = Math.max(0, Math.min(boundedMaxResistance, resistance));
        if (boundedResistance == 0) {
            return 0.0F;
        }

        float coefficient = referenceStressOutput / boundedMaxResistance;
        float requestedCapacity = speedMagnitude / ratedOutputSpeedRpm
                * boundedResistance * coefficient;
        // Only guard IEEE-754 overflow; there is no design-level output cap.
        return Float.isFinite(requestedCapacity) ? requestedCapacity : Float.MAX_VALUE;
    }
}
