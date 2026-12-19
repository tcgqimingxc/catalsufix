package com.catal.aeronautics.sufix.mixin;

import com.catal.aeronautics.sufix.UncappedStressOutput;
import com.enxv.aerouniversaljoint.AeroUniversalJointConfig;
import com.enxv.aerouniversaljoint.content.DampingStressOutputModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(DampingStressOutputModel.class)
public abstract class DampingStressOutputModelMixin {
    /**
     * @author Catal
     * @reason Remove both the configured output ceiling and the blacklist suppression ceiling
     *         from the kinetic conversion bearing's stress model.
     */
    @Overwrite
    public static float calculateCapacity(float speedRpm, int resistance, int maxResistance, boolean suppressed) {
        return UncappedStressOutput.calculateCapacity(
                speedRpm,
                resistance,
                maxResistance,
                AeroUniversalJointConfig.dampingRatedOutputSpeedRpm(),
                AeroUniversalJointConfig.dampingMaxFullSpeedStressOutput());
    }
}
