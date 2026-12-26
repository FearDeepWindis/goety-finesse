package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.api.entities.ally.illager.ILooter;
import com.Polarice3.Goety.common.entities.ai.IllagerChestGoal;
import com.Polarice3.Goety.common.entities.ally.illager.CrusherServant;
import com.goetyfocusrevert.util.ChestCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * CrusherServant.LootOreGoal 有自己的 chestInteract，直接调用
 * SimpleContainer.addItem(itemStack.copy())，遇到堆叠升级产生的 >64 整叠
 * 同样会丢失溢出物品。这里改为使用按槽位上限拆分的安全转移。
 */
@Mixin(targets = "com.Polarice3.Goety.common.entities.ally.illager.CrusherServant$LootOreGoal")
public abstract class CrusherLootOreMixin {

    @Inject(method = "chestInteract", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$chestInteract(Container container, CallbackInfo ci) {
        ci.cancel();
        IllagerChestGoal<?> base = (IllagerChestGoal<?>) (Object) this;
        if (container == null || base.illager == null) {
            return;
        }
        if (!(base.illager.m_9236_() instanceof ServerLevel serverLevel)) {
            return;
        }
        CrusherServant.LootOreGoal<?> goal = (CrusherServant.LootOreGoal<?>) (Object) this;
        SimpleContainer inventory = ((ILooter) base.illager).m_35311_();
        for (ItemStack itemStack : base.getItems(container)) {
            if (!goal.canTake(itemStack, serverLevel)) {
                continue;
            }
            int moved = ChestCompat.moveInto(inventory, itemStack, itemStack.m_41613_());
            if (moved > 0) {
                itemStack.m_41774_(moved);
            }
            container.m_6596_();
        }
    }
}
