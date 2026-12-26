package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.blocks.entities.OminousDecreeBlockEntity;
import com.goetyfocusrevert.util.ChestCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 不详谕令像在 tick 中第二次读取方块实体（用于给灾厄仆从分配箱子目标）。
 * 若该位置是只暴露 IItemHandler 的模组容器，则替换成原版 ChestBlockEntity 代理，
 * 让后续 {@code instanceof ChestBlockEntity} 的判定通过；第一次读取（兵营）不受影响。
 */
@Mixin(OminousDecreeBlockEntity.class)
public abstract class OminousDecreeChestMixin {

    @Redirect(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;m_7702_(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;",
            ordinal = 1))
    private BlockEntity goetyfocusrevert$wrapDecreeChest(Level level, BlockPos pos) {
        return ChestCompat.toChestProxy(level.m_7702_(pos));
    }
}
