package com.catal.aeronautics.sufix;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(AeronauticsUtilitySufix.MOD_ID)
public final class AeronauticsUtilitySufix {
    public static final String MOD_ID = "aeronautics_utility_sufix";
    private static final Logger LOGGER = LogUtils.getLogger();

    public AeronauticsUtilitySufix(IEventBus modBus, ModContainer modContainer) {
        LOGGER.info("Loaded uncapped stress output patch for the kinetic conversion bearing.");
    }
}
