package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.events.IllagerSpawner;
import com.goetyfocusrevert.event.HuntWarningManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives players wearing the Alarming Charm an advance countdown before their illager hunt spawns.
 * Command/force spawns use IllagerSpawner#forceSpawn and are intentionally not affected.
 */
@Mixin(IllagerSpawner.class)
public abstract class IllagerSpawnerMixin {

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/utils/SEHelper;getSoulAmountInt(Lnet/minecraft/world/entity/player/Player;)I"))
    private int goetyfocusrevert$captureSoulLookup(Player player) {
        return HuntWarningManager.captureSoulLookup(player);
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    ordinal = 0,
                    target = "Ljava/util/Map;isEmpty()Z"),
            cancellable = true)
    private void goetyfocusrevert$delayHunt(ServerLevel level, CallbackInfoReturnable<Integer> cir) {
        if (HuntWarningManager.trySchedule((IllagerSpawner) (Object) this, level)) {
            cir.setReturnValue(0);
        }
    }
}
