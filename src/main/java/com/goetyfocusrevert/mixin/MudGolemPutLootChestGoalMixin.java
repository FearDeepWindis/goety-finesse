package com.goetyfocusrevert.mixin;

import com.goetyfocusrevert.util.ChestCompat;
import com.goetyfocusrevert.util.ItemHandlerContainer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 泥傀儡存放多余农产品的内部方法按原版 64 堆叠限制合并；对 IItemHandler
 * 容器替换为按槽位上限分批插入。
 */
@Mixin(targets = "com.Polarice3.Goety.common.entities.ally.golem.MudGolem$GolemPutLootChestGoal")
public abstract class MudGolemPutLootChestGoalMixin {

    @Inject(method = "insertIntoContainer", at = @At("HEAD"), cancellable = true)
    private static void goetyfocusrevert$insertIntoContainer(Container container, ItemStack stack, CallbackInfo ci) {
        if (!(container instanceof ItemHandlerContainer)) {
            return;
        }
        ci.cancel();
        ChestCompat.storeIntoUpgraded(container, stack, stack.m_41613_());
    }
}
