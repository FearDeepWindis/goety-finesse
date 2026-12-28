package com.goetyfocusrevert.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Reverts the other half of Goety 2.5.58.4's necromancer AI change: the summoning spell
 * goal no longer requires the target to be within 12 blocks, so necromancers can start
 * summoning from range again (including all necromancer variants that extend
 * AbstractNecromancer).
 */
@Mixin(targets = "com.Polarice3.Goety.common.entities.neutral.AbstractNecromancer$SummoningSpellGoal")
public abstract class AbstractNecromancerSummoningSpellGoalMixin {

    @Redirect(
            method = "m_8036_",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;m_20270_(Lnet/minecraft/world/entity/Entity;)F"))
    private float goetyfinesse$ignoreSummonRange(LivingEntity target, Entity necromancer) {
        return 0.0F;
    }
}
