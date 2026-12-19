package com.catal.aeronautics.sufix.verification;

import com.catal.aeronautics.sufix.UncappedStressOutput;

/**
 * Standalone regression checks for the pure formula used by the Mixin overwrite.
 * Run with {@code gradlew verifyUncappedStress}.
 */
public final class UncappedStressVerification {
    private static final float RATED_SPEED_RPM = 256.0F;
    private static final float REFERENCE_STRESS = 200_000.0F;
    private static final int MAX_RESISTANCE = 256;
    private static int checks;

    private UncappedStressVerification() {
    }

    public static void main(String[] args) {
        requireClose(REFERENCE_STRESS,
                capacity(256.0F, 256, 256, RATED_SPEED_RPM, REFERENCE_STRESS),
                "rated speed at maximum resistance keeps the reference output");
        requireClose(50_000.0F,
                capacity(256.0F, 64, 256, RATED_SPEED_RPM, REFERENCE_STRESS),
                "below-rated scaling with the default resistance is unchanged");
        requireClose(200_000.0F,
                capacity(1024.0F, 64, 256, RATED_SPEED_RPM, REFERENCE_STRESS),
                "the old 200,000 SU threshold is still reached but not clamped");

        requireClose(400_000.0F,
                capacity(512.0F, 256, 256, RATED_SPEED_RPM, REFERENCE_STRESS),
                "twice rated speed exceeds the former 200,000 SU cap");
        requireClose(800_000.0F,
                capacity(1024.0F, 256, 256, RATED_SPEED_RPM, REFERENCE_STRESS),
                "four times rated speed is not clamped");
        requireClose(400_000.0F,
                capacity(2048.0F, 64, 256, RATED_SPEED_RPM, REFERENCE_STRESS),
                "default resistance can also exceed the former cap above rated speed");
        requireClose(781_250_000.0F,
                capacity(1_000_000.0F, 256, 256, RATED_SPEED_RPM, REFERENCE_STRESS),
                "high input speed keeps increasing output linearly");
        require(capacity(1024.0F, 256, 256, RATED_SPEED_RPM, REFERENCE_STRESS) > REFERENCE_STRESS,
                "output above rated speed must exceed the old 200,000 SU ceiling");

        requireClose(400_000.0F,
                capacity(-512.0F, 256, 256, RATED_SPEED_RPM, REFERENCE_STRESS),
                "negative input rotation uses the same magnitude");
        requireClose(400_000.0F,
                capacity(512.0F, 999, 256, RATED_SPEED_RPM, REFERENCE_STRESS),
                "resistance is still bounded to the configured maximum");
        requireClose(0.0F,
                capacity(512.0F, 0, 256, RATED_SPEED_RPM, REFERENCE_STRESS),
                "zero resistance still produces no stress capacity");
        requireClose(0.0F,
                capacity(0.0F, 256, 256, RATED_SPEED_RPM, REFERENCE_STRESS),
                "zero input speed still produces no stress capacity");
        requireClose(0.0F,
                capacity(1.0E-3F, 256, 256, RATED_SPEED_RPM, REFERENCE_STRESS),
                "the original minimum-speed guard is retained");

        requireClose(0.0F,
                capacity(Float.NaN, 256, 256, RATED_SPEED_RPM, REFERENCE_STRESS),
                "non-finite input speed returns zero");
        requireClose(0.0F,
                capacity(Float.POSITIVE_INFINITY, 256, 256, RATED_SPEED_RPM, REFERENCE_STRESS),
                "infinite input speed returns zero");
        requireClose(0.0F,
                capacity(512.0F, 256, 256, 0.0F, REFERENCE_STRESS),
                "non-positive rated speed returns zero");
        requireClose(0.0F,
                capacity(512.0F, 256, 256, RATED_SPEED_RPM, 0.0F),
                "non-positive reference output returns zero");

        float overflow = capacity(Float.MAX_VALUE, 256, 256, 0.001F, 10_000_000.0F);
        require(overflow == Float.MAX_VALUE,
                "floating-point overflow is saturated to a finite maximum instead of producing NaN/Infinity");

        System.out.println("PASS: " + checks + " uncapped stress checks passed.");
    }

    private static float capacity(float speedRpm, int resistance, int maxResistance,
                                  float ratedOutputSpeedRpm, float referenceStressOutput) {
        return UncappedStressOutput.calculateCapacity(
                speedRpm, resistance, maxResistance, ratedOutputSpeedRpm, referenceStressOutput);
    }

    private static void require(boolean condition, String message) {
        checks++;
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void requireClose(float expected, float actual, String message) {
        checks++;
        float tolerance = Math.max(1.0E-4F, Math.abs(expected) * 1.0E-5F);
        if (Math.abs(expected - actual) > tolerance) {
            throw new AssertionError(message + ": expected=" + expected + ", actual=" + actual);
        }
    }
}
