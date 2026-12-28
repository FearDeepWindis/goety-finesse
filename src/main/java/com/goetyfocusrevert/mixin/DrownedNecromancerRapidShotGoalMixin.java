package com.goetyfocusrevert.mixin;

import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Shortens the gap between each volley of the Drowned Necromancer's Steam Rapid Fire.
 *
 * <p>In Goety's RapidShotGoal each volley fires five missiles every 2 ticks (10 ticks) and
 * waits until spellTime reaches a multiple of 18 ticks before resetting for the next volley.
 * The interval comes from the int constant 18 in m_8037_.</p>
 */
@Mixin(targets = "com.Polarice3.Goety.common.entities.neutral.DrownedNecromancer$RapidShotGoal")
public abstract class DrownedNecromancerRapidShotGoalMixin {

    @ModifyConstant(method = "m_8037_", constant = @Constant(intValue = 18))
    private int goetyfinesse$reduceVolleyInterval(int original) {
        if (GoetyFocusRevertConfig.DROWNED_NECROMANCER_RESTORE_VANILLA.get()) {
            return original;
        }
        return GoetyFocusRevertConfig.DROWNED_STEAM_ROUND_INTERVAL_TICKS.get();
    }
}
