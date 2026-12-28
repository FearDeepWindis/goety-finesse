package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.entities.hostile.cultists.Warlock;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.raid.Raider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hostile Warlock uses Berserk Fungus to buff an allied Raider during a raid (m_6504_).
 * Its ranged goal fires every 20-40 ticks while the raider remains its target, so the
 * raider keeps receiving Speed, Strength and Nausea non-stop. Skip the throw while all
 * three effects are already active; the buff is applied again after they expire.
 */
@Mixin(Warlock.class)
public abstract class WarlockBuffMixin {

    @Inject(method = "m_6504_(Lnet/minecraft/world/entity/LivingEntity;F)V", at = @At("HEAD"), cancellable = true)
    private void goetyfinesse$skipRedundantBerserkFungus(LivingEntity target, float velocity, CallbackInfo ci) {
        if (GoetyFocusRevertConfig.WARLOCK_RESTORE_VANILLA.get()) {
            return;
        }
        Raider self = (Raider) (Object) this;
        if (!(self.m_9236_() instanceof ServerLevel)) {
            return;
        }
        if (!(target instanceof Raider raider)) {
            return;
        }
        if (!self.m_37886_() || raider.m_5448_() == self) {
            return;
        }
        if (hasBerserkBuffs(raider)) {
            ci.cancel();
        }
    }

    private static boolean hasBerserkBuffs(LivingEntity entity) {
        return entity.m_21023_(MobEffects.f_19596_)
                && entity.m_21023_(MobEffects.f_19600_)
                && entity.m_21023_(MobEffects.f_19604_);
    }
}
