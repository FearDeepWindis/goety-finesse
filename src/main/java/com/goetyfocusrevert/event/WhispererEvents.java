package com.goetyfocusrevert.event;

import com.Polarice3.Goety.common.entities.ally.Whisperer;
import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.util.WhispererVineData;
import net.minecraftforge.event.entity.living.LivingConversionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Keeps the Wild Robe/Upgraded flag and the Whispering Focus enchantment
 * snapshot when a Whisperer converts into a Wavewhisperer.
 */
@Mod.EventBusSubscriber(modid = GoetyFocusRevert.MODID)
public final class WhispererEvents {

    private WhispererEvents() {
    }

    @SubscribeEvent
    public static void onLivingConvert(LivingConversionEvent.Post event) {
        if (event.getEntity() instanceof Whisperer original && event.getOutcome() instanceof Whisperer converted) {
            if (original.isUpgraded()) {
                converted.setUpgraded(true);
            }
            WhispererVineData.copy(original, converted);
        }
    }
}
