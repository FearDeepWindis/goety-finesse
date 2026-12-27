package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.api.blocks.entities.ISoulCandle;
import com.Polarice3.Goety.common.blocks.entities.NecroBrazierBlockEntity;
import com.goetyfocusrevert.util.SoulCandleGrowth;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Routes Necro Brazier soul supply through SoulCandleGrowth so the amount
 * added to currentTime matches the amount actually drained from each candle.
 */
@Mixin(NecroBrazierBlockEntity.class)
public abstract class NecroBrazierBlockEntityMixin {

    @Redirect(
            method = "tick()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/api/blocks/entities/ISoulCandle;drainSouls(Lnet/minecraft/core/BlockPos;)V"
            )
    )
    private void goetyfocusrevert$supplySouls(ISoulCandle candle, BlockPos pos) {
        SoulCandleGrowth.supply(candle, ((BlockEntity) (Object) candle).m_58904_(), pos);
    }

    @Redirect(
            method = "tick()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/api/blocks/entities/ISoulCandle;soulDrainAmount()I"
            )
    )
    private int goetyfocusrevert$suppliedAmount(ISoulCandle candle) {
        return SoulCandleGrowth.currentAmount(candle);
    }
}
