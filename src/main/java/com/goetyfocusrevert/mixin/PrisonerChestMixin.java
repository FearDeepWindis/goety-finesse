package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.entities.ally.illager.raider.Prisoner;
import com.Polarice3.Goety.common.items.WaystoneItem;
import com.goetyfocusrevert.util.ChestCompat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 囚徒（Prisoner）用指路石绑定箱子时与 AbstractIllagerServant 做同样的兼容处理。
 */
@Mixin(Prisoner.class)
public abstract class PrisonerChestMixin {

    @Redirect(method = "m_6071_", at = @At(value = "INVOKE",
            target = "Lcom/Polarice3/Goety/common/items/WaystoneItem;getBlockEntity(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private BlockEntity goetyfocusrevert$wrapWaystoneChest(ItemStack stack, Level level) {
        return ChestCompat.toChestProxy(WaystoneItem.getBlockEntity(stack, level));
    }
}
