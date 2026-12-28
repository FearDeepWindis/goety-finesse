package com.goetyfocusrevert.mixin;

import com.goetyfocusrevert.util.PendantOfHungerHelper;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 佩戴饥饿吊坠且吊坠不在冷却时，即使饱食度已满也可以继续吃食物。
 * 冷却期间此效果同样失效。
 * 对应 {@code Player#canEat(boolean)}（SRG m_36391_）。
 */
@Mixin(Player.class)
public abstract class PlayerEatMixin {

    @Inject(method = "m_36391_", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$eatWithPendant(boolean canAlwaysEat, CallbackInfoReturnable<Boolean> cir) {
        Player player = (Player) (Object) this;
        if (PendantOfHungerHelper.isEnabled()
                && PendantOfHungerHelper.isWearingPendant(player)
                && !PendantOfHungerHelper.isOnCooldown(player)) {
            cir.setReturnValue(true);
        }
    }
}
