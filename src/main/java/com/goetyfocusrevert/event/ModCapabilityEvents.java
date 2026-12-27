package com.goetyfocusrevert.event;

import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.capability.ISoulCandleGrowth;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Registers the custom capabilities on the mod event bus.
 */
@Mod.EventBusSubscriber(modid = GoetyFocusRevert.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModCapabilityEvents {

    private ModCapabilityEvents() {
    }

    @SubscribeEvent
    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.register(ISoulCandleGrowth.class);
    }
}
