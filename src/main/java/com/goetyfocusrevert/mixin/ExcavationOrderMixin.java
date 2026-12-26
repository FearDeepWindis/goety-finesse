package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.entities.ai.excavator.ExcavationOrder;
import com.goetyfocusrevert.util.ChestCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 掘地者的挖掘目标判定用 {@code instanceof Container} 保护容器不被挖掉，
 * 模组容器只暴露 IItemHandler，这里用代理让它同样被视为 Container。
 */
@Mixin(ExcavationOrder.class)
public abstract class ExcavationOrderMixin {

    @Redirect(method = "canMine", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;m_7702_(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private BlockEntity goetyfocusrevert$protectModdedContainer(Level level, BlockPos pos) {
        return ChestCompat.toChestProxy(level.m_7702_(pos));
    }
}
