package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.entities.ally.illager.ExcavatorServant;
import com.goetyfocusrevert.util.ChestCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 掘地者（ExcavatorServant）拿镐子/火把并不走 IllagerChestGoal.getChest，
 * 而是使用自己的 getContainer 静态方法，同样只认 ChestBlock 和 Container 方块实体。
 * 这里补上只暴露 IItemHandler 的模组容器（如精妙存储）。
 */
@Mixin(ExcavatorServant.class)
public abstract class ExcavatorContainerMixin {

    @Inject(method = "getContainer", at = @At("RETURN"), cancellable = true)
    private static void goetyfocusrevert$wrapItemHandlerContainer(Level level, BlockPos pos,
                                                                  CallbackInfoReturnable<Container> cir) {
        if (cir.getReturnValue() != null || level == null || pos == null || !level.m_46749_(pos)) {
            return;
        }
        BlockEntity blockEntity = level.m_7702_(pos);
        Container container = ChestCompat.getContainer(blockEntity);
        if (container != null) {
            cir.setReturnValue(container);
        }
    }
}
