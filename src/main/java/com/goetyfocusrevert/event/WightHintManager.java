package com.goetyfocusrevert.event;

import com.Polarice3.Goety.common.events.WightSpawner;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import com.goetyfocusrevert.network.ModNetwork;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Tracks the player whose natural wight spawn (WightSpawner#tick -> summonWight) is running,
 * so the spawn location hint is only sent for natural spawns triggered by that player.
 * Command/force spawns call summonWight directly and never go through {@link #summonFromTick}.
 */
public final class WightHintManager {

    private static final ThreadLocal<ServerPlayer> TRIGGER = new ThreadLocal<>();

    private WightHintManager() {
    }

    public static boolean summonFromTick(ServerLevel level, Player player, int sePercent) {
        ServerPlayer previous = TRIGGER.get();
        TRIGGER.set(player instanceof ServerPlayer serverPlayer ? serverPlayer : null);
        try {
            return WightSpawner.summonWight(level, player, sePercent);
        } finally {
            if (previous == null) {
                TRIGGER.remove();
            } else {
                TRIGGER.set(previous);
            }
        }
    }

    public static void onWightAdded(Entity entity) {
        if (!GoetyFocusRevertConfig.ALERTS_ENABLE_WIGHT_HINT.get()) {
            return;
        }
        ServerPlayer trigger = TRIGGER.get();
        if (trigger == null) {
            return;
        }
        int duration = GoetyFocusRevertConfig.WIGHT_HINT_TICKS.get();
        if (duration <= 0) {
            return;
        }
        if (!(entity instanceof com.Polarice3.Goety.common.entities.hostile.Wight)) {
            return;
        }
        if (!(trigger.m_9236_() instanceof ServerLevel)) {
            return;
        }
        if (!CuriosFinder.hasCurio(trigger, ModItems.ALARMING_CHARM.get())) {
            return;
        }
        ModNetwork.sendWightHint(trigger, entity.m_20185_(), entity.m_20186_(), entity.m_20189_(), duration);
    }

    public static void clear() {
        TRIGGER.remove();
    }
}
