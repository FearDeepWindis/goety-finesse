package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.entities.ally.golem.MudGolem;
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
 * 泥傀儡自己的 getContainerAt 只认 ChestBlock 和 Container 方块实体，
 * 补上 IItemHandler 容器以便识别模组箱子的空位。
 */
@Mixin(MudGolem.class)
public abstract class MudGolemContainerMixin {

    @Inject(method = "getContainerAt", at = @At("RETURN"), cancellable = true)
    private void goetyfocusrevert$wrapItemHandlerContainer(BlockPos pos, CallbackInfoReturnable<Container> cir) {
        Level level = ((MudGolem) (Object) this).m_9236_();
        if (cir.getReturnValue() != null || pos == null || level == null || !level.m_46749_(pos)) {
            return;
        }
        BlockEntity blockEntity = level.m_7702_(pos);
        Container container = ChestCompat.getContainer(blockEntity);
        if (container != null) {
            cir.setReturnValue(container);
        }
    }
}
