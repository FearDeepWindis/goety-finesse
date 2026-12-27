package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.entities.ai.IllagerChestGoal;
import com.Polarice3.Goety.common.entities.ally.illager.raider.Prisoner;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prisoner.PrisonerGetPickChestGoal.chestInteract moves the whole chest stack
 * ({@code itemStack.m_278832_()}) into the prisoner's main hand. A chest with
 * Sophisticated Storage stack upgrades can hold many pickaxes in one slot, so
 * the prisoner would equip the entire stack and later drop it stacked. Take
 * exactly one pickaxe and leave the rest in the chest.
 */
@Mixin(targets = "com.Polarice3.Goety.common.entities.ally.illager.raider.Prisoner$PrisonerGetPickChestGoal")
public abstract class PrisonerGetPickChestGoalMixin {

    @Inject(method = "chestInteract", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$chestInteract(Container container, CallbackInfo ci) {
        ci.cancel();
        IllagerChestGoal<?> base = (IllagerChestGoal<?>) (Object) this;
        if (container == null || base.illager == null || !(base.illager instanceof Prisoner prisoner)) {
            return;
        }
        if (!prisoner.m_21205_().m_41619_()) {
            return;
        }
        for (ItemStack itemStack : base.getItems(container)) {
            if (itemStack.m_41619_()) {
                continue;
            }
            prisoner.m_8061_(EquipmentSlot.MAINHAND, itemStack.m_255036_(1));
            itemStack.m_41774_(1);
            container.m_6596_();
            return;
        }
    }
}
