package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.api.entities.ally.illager.ILooter;
import com.Polarice3.Goety.common.entities.ai.IllagerChestGoal;
import com.Polarice3.Goety.common.entities.ally.illager.raider.Prisoner;
import com.goetyfocusrevert.util.ChestCompat;
import com.goetyfocusrevert.util.ItemHandlerContainer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 囚徒存放战利品的目标在合并时同样使用 min(容器上限, 物品最大堆叠)，
 * 且只在合并失败后尝试空槽；改为对 IItemHandler 容器按槽位上限分批存放。
 */
@Mixin(targets = "com.Polarice3.Goety.common.entities.ally.illager.raider.Prisoner$PrisonerPutLootChestGoal")
public abstract class PrisonerPutLootChestGoalMixin {

    @Inject(method = "chestInteract", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$chestInteract(Container container, CallbackInfo ci) {
        if (!(container instanceof ItemHandlerContainer)) {
            return;
        }
        ci.cancel();
        IllagerChestGoal<?> base = (IllagerChestGoal<?>) (Object) this;
        if (!(base.illager instanceof Prisoner prisoner)) {
            return;
        }
        SimpleContainer inventory = ((ILooter) prisoner).m_35311_();
        for (int invSlot = 0; invSlot < inventory.m_6643_(); ++invSlot) {
            ItemStack itemStack = inventory.m_8020_(invSlot);
            if (itemStack.m_41619_() || !base.predicate.test(itemStack)) {
                continue;
            }
            ChestCompat.storeIntoUpgraded(container, itemStack, itemStack.m_41613_());
        }
    }
}
