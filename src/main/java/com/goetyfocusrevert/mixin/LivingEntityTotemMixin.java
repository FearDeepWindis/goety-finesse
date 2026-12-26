package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.goetyfocusrevert.util.PendantOfHungerHelper;
import com.goetyfocusrevert.util.VoodooDollHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 致命伤害保护：在 {@code LivingEntity#checkTotemDeathProtection} 的最前面处理。
 * 优先级高于原版不死图腾，也高于 LivingEntity 死亡时由 Goety 触发的灵魂方舟/图腾复活。
 * 先尝试饥饿吊坠复活，失败后再尝试巫毒娃娃与绑定仆从换位。
 */
@Mixin(value = LivingEntity.class, priority = 2000)
public abstract class LivingEntityTotemMixin {

    @Inject(method = "m_21262_", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$pendantRevive(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof Player player)) {
            return;
        }
        Level level = player.m_9236_();
        if (level.f_46443_) {
            return;
        }
        ItemStack pendant = CuriosFinder.findCurio(player, ModItems.PENDANT_OF_HUNGER.get());
        if (!pendant.m_41619_() && PendantOfHungerHelper.tryRevive(player, pendant, level)) {
            cir.setReturnValue(true);
            return;
        }
        if (level instanceof ServerLevel && player instanceof ServerPlayer serverPlayer) {
            if (VoodooDollHelper.tryLethalSwap(serverPlayer)) {
                cir.setReturnValue(true);
            }
        }
    }
}
