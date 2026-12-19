package com.catal.aeronautics.sufix.mixin;

import com.enxv.aerouniversaljoint.content.DampingStressBearingBlockItem;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DampingStressBearingBlockItem.class)
public abstract class DampingStressBearingBlockItemMixin {
    private static final String LEGACY_CAP_TOOLTIP_KEY =
            "tooltip.aeronautics_utility_objects.damping_bearing_stress";
    private static final String UNCAPPED_TOOLTIP_KEY =
            "tooltip.aeronautics_utility_sufix.damping_bearing_stress";

    @Inject(method = "appendHoverText", at = @At("TAIL"))
    private void sufix$replaceStressLimitTooltip(ItemStack stack, TooltipContext context,
                                                 List<Component> tooltipComponents, TooltipFlag tooltipFlag,
                                                 CallbackInfo callback) {
        tooltipComponents.removeIf(DampingStressBearingBlockItemMixin::isLegacyStressLimitLine);
        tooltipComponents.add(Component.translatable(UNCAPPED_TOOLTIP_KEY)
                .withStyle(ChatFormatting.DARK_GRAY));
    }

    private static boolean isLegacyStressLimitLine(Component component) {
        ComponentContents contents = component.getContents();
        return contents instanceof TranslatableContents translatable
                && LEGACY_CAP_TOOLTIP_KEY.equals(translatable.getKey());
    }
}
