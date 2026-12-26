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
 * 粉碎者存放已熔炼矿物的静态 insert 方法按原版 64 堆叠限制合并；对
 * IItemHandler 容器替换为按槽位上限分批插入。
 */
@Mixin(targets = "com.Polarice3.Goety.common.entities.ally.illager.CrusherServant$StoreSmeltedGoal")
public abstract class CrusherStoreSmeltedGoalMixin {

    @Inject(method = "insert", at = @At("HEAD"), cancellable = true)
    private static void goetyfocusrevert$insert(Container container, ItemStack itemStack, CallbackInfo ci) {
        if (!(container instanceof ItemHandlerContainer)) {
            return;
        }
        ci.cancel();
        ChestCompat.storeIntoUpgraded(container, itemStack, itemStack.m_41613_());
    }
}
