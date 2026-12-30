package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.events.WightSpawner;
import com.goetyfocusrevert.event.WightHintManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Sends the wight spawn location hint only when the wight comes from the natural per-tick spawn
 * of a player wearing the Alarming Charm. forceSpawn() does not go through tick(), so the command
 * path stays untouched. No @Redirect is placed on the summonWight call sites in tick(), because
 * other addons (for example Goety Refresh) redirect those same call sites and redirects cannot
 * share an invocation.
 */
@Mixin(WightSpawner.class)
public abstract class WightSpawnerMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void goetyfocusrevert$beginNaturalTick(ServerLevel level, CallbackInfoReturnable<Integer> cir) {
        WightHintManager.beginNaturalTick();
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void goetyfocusrevert$endNaturalTick(ServerLevel level, CallbackInfoReturnable<Integer> cir) {
        WightHintManager.endNaturalTick();
    }

    @Inject(method = "summonWight", at = @At("HEAD"))
    private static void goetyfocusrevert$captureTrigger(ServerLevel level, Player player, int sePercent,
            CallbackInfoReturnable<Boolean> cir) {
        WightHintManager.captureNaturalTrigger(player);
    }

    @Inject(method = "summonWight", at = @At("RETURN"))
    private static void goetyfocusrevert$releaseTrigger(ServerLevel level, Player player, int sePercent,
            CallbackInfoReturnable<Boolean> cir) {
        WightHintManager.releaseTrigger();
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
