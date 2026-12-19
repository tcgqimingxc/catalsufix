package com.catal.aeronautics.sufix.mixin;

import com.enxv.aerouniversaljoint.content.DampingStressBearingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(DampingStressBearingBlockEntity.class)
public abstract class DampingStressBearingBlockEntityMixin {
    /**
     * @author Catal
     * @reason Stress output is now uncapped even when a previously blacklisted block is attached.
     *         The bearing must no longer scan for those blocks, flip its suppressed state, or show the
     *         old "limited to 40,000 SU" warning in its goggle tooltip.
     */
    @Overwrite
    private void refreshStressOutputSuppressionState() {
    }
}
