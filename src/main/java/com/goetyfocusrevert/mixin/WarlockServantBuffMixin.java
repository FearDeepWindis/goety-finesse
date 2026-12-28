package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.entities.ally.illager.cultist.WarlockServant;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Warlock Servant's ranged attack (m_6504_) throws a Berserk Fungus at an allied Mob that
 * is fighting (m_5448_() != target) to buff it. Goety fires that buff every 20-40 ticks
 * regardless of whether the ally already has the buff, so the ally is hit with Speed,
 * Strength and Nausea non-stop. Skip the throw while all three effects are already active
 * on the ally; it is cast again once they run out.
 */
@Mixin(WarlockServant.class)
public abstract class WarlockServantBuffMixin {

    @Inject(method = "m_6504_(Lnet/minecraft/world/entity/LivingEntity;F)V", at = @At("HEAD"), cancellable = true)
    private void goetyfinesse$skipRedundantBerserkFungus(LivingEntity target, float velocity, CallbackInfo ci) {
        if (GoetyFocusRevertConfig.WARLOCK_RESTORE_VANILLA.get()) {
            return;
        }
        WarlockServant self = (WarlockServant) (Object) this;
        if (!(self.m_9236_() instanceof ServerLevel)) {
            return;
        }
        if (!self.isAlliedTarget(target) || self.m_5448_() == target) {
            return;
        }
        if (hasBerserkBuffs(target)) {
            ci.cancel();
        }
    }

    private static boolean hasBerserkBuffs(LivingEntity entity) {
        return entity.m_21023_(MobEffects.f_19596_)
                && entity.m_21023_(MobEffects.f_19600_)
                && entity.m_21023_(MobEffects.f_19604_);
    }
}
