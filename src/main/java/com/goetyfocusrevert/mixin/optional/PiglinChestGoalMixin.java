package com.goetyfocusrevert.mixin.optional;

import com.goetyfocusrevert.util.ChestCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Goety Ominous piglin servants use their own {@code PiglinChestGoal#getChest},
 * which only accepts vanilla {@code Container} block entities. Wrap modded
 * containers that expose a Forge item handler (e.g. Sophisticated Storage).
 */
@Mixin(targets = "com.qiuyue.goetyominous.common.entities.ai.PiglinChestGoal")
public abstract class PiglinChestGoalMixin {

    @Inject(method = "getChest", at = @At("RETURN"), cancellable = true)
    private void goetyfocusrevert$wrapContainer(LevelReader world, BlockPos pos,
                                                 CallbackInfoReturnable<Container> cir) {
        if (cir.getReturnValue() != null || world == null || pos == null) {
            return;
        }
        BlockEntity blockEntity = world.m_7702_(pos);
        Container container = ChestCompat.getContainer(blockEntity);
        if (container != null) {
            cir.setReturnValue(container);
        }
    }
}
