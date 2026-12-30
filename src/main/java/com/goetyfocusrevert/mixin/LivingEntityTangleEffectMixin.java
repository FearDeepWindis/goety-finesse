package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.goetyfocusrevert.util.EnderlingBindingManager;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityTangleEffectMixin {

    @Inject(method = "m_21023_", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$virtualTangled(MobEffect effect, CallbackInfoReturnable<Boolean> cir) {
        if (effect == GoetyEffects.TANGLED.get()) {
            LivingEntity self = (LivingEntity) (Object) this;
            if (EnderlingBindingManager.isBoundBoss(self)) {
                cir.setReturnValue(Boolean.TRUE);
            }
        }
    }
}
