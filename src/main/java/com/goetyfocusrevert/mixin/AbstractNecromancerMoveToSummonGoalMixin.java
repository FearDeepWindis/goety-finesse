package com.goetyfocusrevert.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Reverts Goety 2.5.58.4's "necromancer walks closer before casting" behaviour.
 *
 * <p>MoveToSummonGoal is an inner goal of AbstractNecromancer and is registered by every
 * necromancer variant (Cairn/Mossy/Wither/Drowned, hostile and servant). Disabling its
 * canUse() leaves the goal registered but never running, which restores the pre-2.5.58.4
 * behaviour for all necromancers without touching their other goals.</p>
 */
@Mixin(targets = "com.Polarice3.Goety.common.entities.neutral.AbstractNecromancer$MoveToSummonGoal")
public abstract class AbstractNecromancerMoveToSummonGoalMixin {

    @Inject(method = "m_8036_", at = @At("HEAD"), cancellable = true)
    private void goetyfinesse$disableMoveCloser(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
