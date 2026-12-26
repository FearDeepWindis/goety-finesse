package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.events.WightSpawner;
import com.goetyfocusrevert.event.WightHintManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Sends the wight spawn location hint only when the wight comes from the natural per-tick spawn
 * of a player wearing the Alarming Charm. forceSpawn() does not go through tick(), so the command
 * path stays untouched.
 */
@Mixin(WightSpawner.class)
public abstract class WightSpawnerMixin {

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    ordinal = 0,
                    target = "Lcom/Polarice3/Goety/common/events/WightSpawner;summonWight(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/player/Player;I)Z"))
    private boolean goetyfocusrevert$hintSummon0(ServerLevel level, Player player, int sePercent) {
        return WightHintManager.summonFromTick(level, player, sePercent);
    }

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    ordinal = 1,
                    target = "Lcom/Polarice3/Goety/common/events/WightSpawner;summonWight(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/player/Player;I)Z"))
    private boolean goetyfocusrevert$hintSummon1(ServerLevel level, Player player, int sePercent) {
        return WightHintManager.summonFromTick(level, player, sePercent);
    }

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    ordinal = 2,
                    target = "Lcom/Polarice3/Goety/common/events/WightSpawner;summonWight(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/player/Player;I)Z"))
    private boolean goetyfocusrevert$hintSummon2(ServerLevel level, Player player, int sePercent) {
        return WightHintManager.summonFromTick(level, player, sePercent);
    }

    @Redirect(
            method = "summonWight",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;m_7967_(Lnet/minecraft/world/entity/Entity;)Z"))
    private static boolean goetyfocusrevert$hintOnWightAdded(ServerLevel level, Entity entity) {
        boolean added = level.m_7967_(entity);
        if (added) {
            WightHintManager.onWightAdded(entity);
        }
        return added;
    }
}
