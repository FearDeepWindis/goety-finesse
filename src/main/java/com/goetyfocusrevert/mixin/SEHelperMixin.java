package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.utils.SEHelper;
import com.goetyfocusrevert.util.ArcaReviveHelper;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 灵魂方舟复活入口：
 * 1) 若玩家携带设置了自选复活点的方舟指针且该点存在安全落脚点，则直接在那里复活；
 *    否则放行 Goety 原版逻辑，回到灵魂方舟（或指路石复活点）。
 * 2) 原版成功把玩家拉回灵魂方舟时，记录传送前的位置，供方舟指针右键自己的灵魂方舟返回。
 */
@Mixin(SEHelper.class)
public abstract class SEHelperMixin {

    @Inject(method = "teleportToArca", at = @At("HEAD"), cancellable = true)
    private static void goetyfocusrevert$reviveAtCompassPoint(Player player, CallbackInfoReturnable<Boolean> cir) {
        ArcaReviveHelper.clearPendingSource();
        if (ArcaReviveHelper.tryCompassRevive(player)) {
            cir.setReturnValue(true);
            return;
        }
        ArcaReviveHelper.savePendingSource(player);
    }

    @Inject(method = "teleportToArca", at = @At("RETURN"))
    private static void goetyfocusrevert$recordArcaPullSource(Player player, CallbackInfoReturnable<Boolean> cir) {
        ArcaReviveHelper.Source source = ArcaReviveHelper.takePendingSource();
        if (source != null && Boolean.TRUE.equals(cir.getReturnValue())) {
            ArcaReviveHelper.recordLastArcaPull(player, source);
        }
    }
}
