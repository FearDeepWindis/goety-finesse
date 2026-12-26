package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.utils.SEHelper;
import com.goetyfocusrevert.util.PendantOfHungerHelper;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 玩家击杀生物获得灵魂能量时，把总能量的一半分流进已佩戴的饥饿吊坠。
 * 只改 rawHandleKill 里那一次玩家灵魂发放调用，其它灵魂来源不受影响。
 */
@Mixin(SEHelper.class)
public abstract class SEHelperSoulMixin {

    @Redirect(
            method = "rawHandleKill",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/utils/SEHelper;increaseSouls(Lnet/minecraft/world/entity/player/Player;I)V"))
    private static void goetyfocusrevert$routeKillSouls(Player player, int soulGain) {
        PendantOfHungerHelper.routeKillSouls(player, soulGain);
    }
}
