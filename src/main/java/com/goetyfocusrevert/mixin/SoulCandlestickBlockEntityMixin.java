package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.api.blocks.entities.ISoulCandle;
import com.Polarice3.Goety.common.blocks.entities.CursedCageBlockEntity;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import com.goetyfocusrevert.util.SoulCandleGrowth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Makes Soul Candlesticks use the grown supply amount and lets them drain the
 * last point in a cage as well (Goety originally used a strict '>' check, which
 * created one free point of progress when exactly equal).
 */
@Mixin(com.Polarice3.Goety.common.blocks.entities.SoulCandlestickBlockEntity.class)
public abstract class SoulCandlestickBlockEntityMixin {

    public int soulDrainAmount() {
        return SoulCandleGrowth.currentAmount((ISoulCandle) (Object) this);
    }

    @Redirect(
            method = "drainSouls(ILnet/minecraft/core/BlockPos;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/common/blocks/entities/CursedCageBlockEntity;getSouls()I"
            )
    )
    private int goetyfocusrevert$inclusiveSouls(CursedCageBlockEntity cage) {
        if (!GoetyFocusRevertConfig.SOUL_CANDLE_ENABLE_GROWTH.get()) {
            return cage.getSouls();
        }
        return cage.getSouls() + 1;
    }
}
