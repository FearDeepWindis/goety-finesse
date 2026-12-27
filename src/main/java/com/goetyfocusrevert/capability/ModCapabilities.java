package com.goetyfocusrevert.capability;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

/**
 * Custom Forge capability tokens for Goety Finesse.
 */
public final class ModCapabilities {

    public static final Capability<ISoulCandleGrowth> SOUL_CANDLE_GROWTH =
            CapabilityManager.get(new CapabilityToken<>() {
            });

    private ModCapabilities() {
    }
}
