package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import com.Polarice3.Goety.common.items.WaystoneItem;
import com.goetyfocusrevert.util.ChestCompat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 指路石绑定箱子时，把任何带库存的方块实体（含只暴露 IItemHandler 的模组容器）
 * 伪装成原版 ChestBlockEntity，从而继续复用 Goety 原有的绑定/领队广播流程。
 */
@Mixin(AbstractIllagerServant.class)
public abstract class AbstractIllagerServantChestMixin {

    @Redirect(method = "m_6071_", at = @At(value = "INVOKE",
            target = "Lcom/Polarice3/Goety/common/items/WaystoneItem;getBlockEntity(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private BlockEntity goetyfocusrevert$wrapWaystoneChest(ItemStack stack, Level level) {
        return ChestCompat.toChestProxy(WaystoneItem.getBlockEntity(stack, level));
    }
}
