package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.entities.ai.IllagerChestGoal;
import com.Polarice3.Goety.common.entities.ai.IllagerPutLootChestGoal;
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
 * 灾厄仆从往箱子存放战利品时，原版合并逻辑按物品最大堆叠（64）计算，
 * 精妙存储的堆叠升级槽位（如 128）因此不会被利用，箱子看似已满时也无法继续存放。
 * 对 IItemHandler 包装容器改用按槽位上限分批插入。
 */
@Mixin(IllagerPutLootChestGoal.class)
public abstract class IllagerPutLootChestGoalMixin {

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
        if (optional.isPresent()) {
            ItemStack itemStack = optional.get();
            ChestCompat.storeIntoUpgraded(container, itemStack, itemStack.m_41613_());
        }
    }
}
