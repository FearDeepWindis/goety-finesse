package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.entities.ai.IllagerChestGoal;
import com.Polarice3.Goety.common.entities.ai.IllagerPutFoodChestGoal;
import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import com.goetyfocusrevert.util.ChestCompat;
import com.goetyfocusrevert.util.ItemHandlerContainer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

/**
 * 存放多余食物的目标同样按原版 64 堆叠计算容量；对 IItemHandler 容器
 * 按实际槽位上限（堆叠升级）分批插入。
 */
@Mixin(IllagerPutFoodChestGoal.class)
public abstract class IllagerPutFoodChestGoalMixin {

    @Inject(method = "chestInteract", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$chestInteract(Container container, CallbackInfo ci) {
        if (!(container instanceof ItemHandlerContainer)) {
            return;
        }
        ci.cancel();
        IllagerChestGoal<?> base = (IllagerChestGoal<?>) (Object) this;
        if (!(base.illager instanceof AbstractIllagerServant servant)) {
            return;
        }
        Optional<ItemStack> optional = servant.itemsInInv(base.predicate).stream().findFirst();
        if (optional.isEmpty()) {
            return;
        }
        ItemStack itemStack = optional.get();
        int h = 0;
        if (itemStack.m_41613_() > itemStack.m_41741_() / 2) {
            h = itemStack.m_41613_() / 2;
        }
        if (itemStack.m_41613_() > 24) {
            h = itemStack.m_41613_() - 24;
        }
        if (h > 0) {
            ChestCompat.storeIntoUpgraded(container, itemStack, h);
        }
    }
}
