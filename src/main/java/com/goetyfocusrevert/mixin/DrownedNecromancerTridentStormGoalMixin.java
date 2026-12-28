package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.utils.MathHelper;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Makes the Drowned Necromancer's Trident Storm action last as long as its STORM animation
 * (2.5s / 50 ticks) instead of locking the mob for 5 seconds.
 *
 * <p>Goety starts the goal with spellTime=100 (5s), but switches the animation to IDLE once
 * spellTime drops to secondsToTicks(2.5f). We start at 50 ticks and keep the animation
 * running until spellTime reaches 0, where the cooldown and spell state are still applied
 * by the original code.</p>
 */
@Mixin(targets = "com.Polarice3.Goety.common.entities.neutral.DrownedNecromancer$TridentStormGoal")
public abstract class DrownedNecromancerTridentStormGoalMixin {

    @Shadow
    protected int spellTime;

    @Inject(method = "m_8056_", at = @At("TAIL"))
    private void goetyfinesse$alignStormWithAnimation(CallbackInfo ci) {
        if (GoetyFocusRevertConfig.DROWNED_NECROMANCER_RESTORE_VANILLA.get()) {
            return;
        }
        this.spellTime = 50;
    }

    @Redirect(
            method = "m_8037_",
            at = @At(
                    value = "INVOKE",
                    ordinal = 0,
                    target = "Lcom/Polarice3/Goety/utils/MathHelper;secondsToTicks(F)I"))
    private int goetyfinesse$keepStormAnimationUntilEnd(float seconds) {
        if (GoetyFocusRevertConfig.DROWNED_NECROMANCER_RESTORE_VANILLA.get()) {
            return MathHelper.secondsToTicks(seconds);
        }
        return 0;
    }
}
