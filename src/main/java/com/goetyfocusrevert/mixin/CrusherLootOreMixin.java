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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * CrusherServant.LootOreGoal 有自己的 chestInteract，直接调用
 * SimpleContainer.addItem(itemStack.copy())，遇到堆叠升级产生的 >64 整叠
 * 同样会丢失溢出物品。这里改为使用按槽位上限拆分的安全转移。
 */
@Mixin(targets = "com.Polarice3.Goety.common.entities.ally.illager.CrusherServant$LootOreGoal")
public abstract class CrusherLootOreMixin {

    /**
     * LootOreGoal.m_8036_() consults the unmodified hasAnythingToTake/canTake,
     * which test the whole chest stack (possibly far over 64 in a
     * stack-upgraded chest). When the servant inventory only has room that
     * contradicts chestInteract's reserve-aware limit, the goal keeps
     * starting, walks to the chest and takes nothing forever. Override the
     * availability check with the exact same rule used by chestInteract.
     */
    @Inject(method = "hasAnythingToTake", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$hasAnythingToTake(ServerLevel serverLevel,
                                                    CallbackInfoReturnable<Boolean> cir) {
        IllagerChestGoal<?> base = (IllagerChestGoal<?>) (Object) this;
        if (serverLevel == null || base.illager == null) {
            return;
        }
        Container container = base.getChest(serverLevel, ((ILooter) base.illager).getChestPos());
        if (container == null) {
            cir.setReturnValue(false);
            return;
        }
        CrusherServant.LootOreGoal<?> goal = (CrusherServant.LootOreGoal<?>) (Object) this;
        SimpleContainer inventory = ((ILooter) base.illager).m_35311_();
        for (ItemStack itemStack : base.getItems(container)) {
            if (itemStack.m_41619_()) {
                continue;
            }
            boolean smeltable = CrusherServant.canBeSmelted(itemStack, serverLevel);
            int wanted = Math.min(itemStack.m_41613_(), itemStack.m_41741_());
            if (wanted <= 0 || !goal.canTake(itemStack.m_255036_(wanted), serverLevel)) {
                continue;
            }
            int reserve = smeltable ? 1 : 3;
            if (ChestCompat.maxMovable(inventory, itemStack, wanted, reserve) > 0) {
                cir.setReturnValue(true);
                return;
            }
        }
        cir.setReturnValue(false);
    }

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
            if (itemStack.m_41619_()) {
                continue;
            }
            boolean smeltable = CrusherServant.canBeSmelted(itemStack, serverLevel);
            int wanted = Math.min(itemStack.m_41613_(), itemStack.m_41741_());
            // LootOreGoal.canTake tests inventory.canAddItem with the whole
            // chest stack. A stack-upgraded slot can hold far more than one
            // normal stack, which would wrongly reject the entire stack even
            // when a single normal stack fits. Test the capped probe instead.
            if (wanted <= 0 || !goal.canTake(itemStack.m_255036_(wanted), serverLevel)) {
                continue;
            }
            // Smelted output needs a free slot for count>1 stacks. For
            // non-smeltable crafting ingredients Goety's original canTake
            // stops once fewer than 4 slots remain; reserving 3 here mirrors
            // that (one more stack may be taken down to 3 free slots).
            int reserve = smeltable ? 1 : 3;
            int take = Math.min(wanted, ChestCompat.maxMovable(inventory, itemStack, wanted, reserve));
            if (take <= 0) {
                continue;
            }
            int moved = ChestCompat.moveInto(inventory, itemStack, take);
            if (moved > 0) {
                itemStack.m_41774_(moved);
            }
            container.m_6596_();
        }
    }
}
