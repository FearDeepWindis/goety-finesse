package com.goetyfocusrevert.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Reverts the other half of Goety 2.5.58.4's necromancer AI change: the summoning spell
 * goal no longer requires the target to be within 12 blocks, so necromancers can start
 * summoning from range again (including all necromancer variants that extend
 * AbstractNecromancer).
 */
@Mixin(targets = "com.Polarice3.Goety.common.entities.neutral.AbstractNecromancer$SummoningSpellGoal")
public abstract class AbstractNecromancerSummoningSpellGoalMixin {

    private static final String DROWNED_SUMMON_SERVANT_SPELL =
            "com.Polarice3.Goety.common.entities.neutral.DrownedNecromancer$SummonServantSpell";

    @Shadow
    protected int spellTime;

    @Redirect(
            method = "m_8036_",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;m_20270_(Lnet/minecraft/world/entity/Entity;)F"))
    private float goetyfinesse$ignoreSummonRange(LivingEntity target, Entity necromancer) {
        return 0.0F;
    }

    /**
     * Drowned Necromancer's SummonServantSpell casts at spellTime == timeToCast() (26 of 36),
     * then keeps the mob locked and in the SUMMON animation for the remaining 26 ticks.
     * Ending the goal on the cast tick lets it resume moving/attacking immediately.
     */
    @Inject(
            method = "m_8037_",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/common/entities/neutral/AbstractNecromancer$SummoningSpellGoal;castSpell()V",
                    shift = At.Shift.AFTER))
    private void goetyfinesse$finishDrownedSummonImmediately(CallbackInfo ci) {
        if (DROWNED_SUMMON_SERVANT_SPELL.equals(this.getClass().getName())) {
            this.spellTime = 0;
        }
    }
}
