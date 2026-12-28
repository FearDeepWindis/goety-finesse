package com.goetyfocusrevert.mixin;

import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Only fixes the Drowned Necromancer's summon recovery: SummonServantSpell casts at
 * spellTime == timeToCast() (26 of 36), then keeps the mob locked and in the SUMMON
 * animation for the remaining 26 ticks. Ending the goal on the cast tick lets it
 * resume moving/attacking immediately. Goety's original 12-block summon range gate
 * (and the parent necromancers' MoveToSummonGoal) are left untouched.
 */
@Mixin(targets = "com.Polarice3.Goety.common.entities.neutral.AbstractNecromancer$SummoningSpellGoal")
public abstract class AbstractNecromancerSummoningSpellGoalMixin {

    private static final String DROWNED_SUMMON_SERVANT_SPELL =
            "com.Polarice3.Goety.common.entities.neutral.DrownedNecromancer$SummonServantSpell";

    @Shadow
    protected int spellTime;

    @Inject(
            method = "m_8037_",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/common/entities/neutral/AbstractNecromancer$SummoningSpellGoal;castSpell()V",
                    shift = At.Shift.AFTER))
    private void goetyfinesse$finishDrownedSummonImmediately(CallbackInfo ci) {
        if (GoetyFocusRevertConfig.DROWNED_NECROMANCER_RESTORE_VANILLA.get()) {
            return;
        }
        if (DROWNED_SUMMON_SERVANT_SPELL.equals(this.getClass().getName())) {
            this.spellTime = 0;
        }
    }

    @Redirect(
            method = "m_8036_",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;m_20270_(Lnet/minecraft/world/entity/Entity;)F"))
    private float goetyfinesse$restoreSummonRange(LivingEntity receiver, Entity other) {
        if (GoetyFocusRevertConfig.NECROMANCER_RESTORE_VANILLA_RANGE.get()) {
            return receiver.m_20270_(other);
        }
        return 0.0F;
    }
}
