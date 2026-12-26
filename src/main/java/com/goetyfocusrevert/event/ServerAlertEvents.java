package com.goetyfocusrevert.event;

import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.util.VoodooDollHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Server-side tick driver for the delayed hunt warning.
 */
@Mod.EventBusSubscriber(modid = GoetyFocusRevert.MODID)
public final class ServerAlertEvents {

    private ServerAlertEvents() {
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel) {
            HuntWarningManager.serverTick();
            VoodooDollHelper.serverTick((ServerLevel) event.level);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        HuntWarningManager.clear();
        WightHintManager.clear();
    }
}
