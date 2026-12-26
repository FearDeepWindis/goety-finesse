package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.entities.ally.golem.MudGolem;
import com.Polarice3.Goety.common.items.WaystoneItem;
import com.goetyfocusrevert.util.ChestCompat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 泥傀儡用指路石绑定箱子时同样只接受 ChestBlockEntity，补上模组容器代理。
 */
@Mixin(MudGolem.class)
public abstract class MudGolemChestMixin {

    @Redirect(method = "m_6071_", at = @At(value = "INVOKE",
            target = "Lcom/Polarice3/Goety/common/items/WaystoneItem;getBlockEntity(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private BlockEntity goetyfocusrevert$wrapWaystoneChest(ItemStack stack, Level level) {
        return ChestCompat.toChestProxy(WaystoneItem.getBlockEntity(stack, level));
    }
}
