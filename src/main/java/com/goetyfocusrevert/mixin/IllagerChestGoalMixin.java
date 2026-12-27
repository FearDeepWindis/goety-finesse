package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.entities.ai.IllagerChestGoal;
import com.Polarice3.Goety.api.entities.ally.illager.ILooter;
import com.Polarice3.Goety.common.entities.ally.illager.CrusherServant;
import com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant;
import com.goetyfocusrevert.util.ChestCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Goety 的 {@code IllagerChestGoal.getChest} 只接受原版 Container 方块实体。
 * 返回 null 时再尝试把只暴露 IItemHandler 的模组容器（如精妙存储）包成 Container。
 */
@Mixin(IllagerChestGoal.class)
public abstract class IllagerChestGoalMixin {

    @Shadow
    public RaiderServant illager;

    /**
     * 精妙存储的堆叠升级可以让单个槽位存放超过原版 64 的物品。
     * Goety 原版 takeFromChest 把整叠物品交给 SimpleContainer.addItem，
     * 而 SimpleContainer 在空槽放置时会先把整叠放入再截断到 64，溢出部分丢失。
     * 这里按 SimpleContainer 单槽上限分批转移，保证箱子只减少实际进入仆从背包的数量。
     */
    @Inject(method = "takeFromChest", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$takeFromChest(Container container, ItemStack itemStack, int amount,
                                                 CallbackInfo ci) {
        ci.cancel();
        if (container == null || itemStack == null || itemStack.m_41619_() || amount <= 0 || this.illager == null) {
            return;
        }
        int maxStack = itemStack.m_41741_();
        // "Take the whole stack" callers (e.g. Crusher saddle/putty looting)
        // pass the chest stack's full count. In a stack-upgraded chest that
        // count can be far beyond one normal stack; cap those requests to one
        // normal stack (or one item for unstackable equipment) so a single
        // servant does not vacuum the entire upgraded stack in one visit.
        // Small explicit requests (12-item loot goals, Chef amounts) keep
        // their original limit.
        int wanted = Math.min(amount, itemStack.m_41613_());
        if (amount >= itemStack.m_41613_() && itemStack.m_41613_() > Math.max(12, maxStack)) {
            wanted = Math.min(wanted, maxStack);
        }
        if (wanted <= 0) {
            return;
        }
        SimpleContainer inventory = ((ILooter) this.illager).m_35311_();
        // The Crusher needs at least one free slot so its SmeltingGoal can
        // accept smelted outputs (its canSmeltStack requires canAddItem for
        // stacks larger than one). Other raiders use addOrDrop outputs and
        // keep the original no-reserve behaviour.
        int reserve = this.illager instanceof CrusherServant ? 1 : 0;
        int take = Math.min(wanted, ChestCompat.maxMovable(inventory, itemStack, wanted, reserve));
        if (take <= 0) {
            return;
        }
        int moved = ChestCompat.moveInto(inventory, itemStack, take);
        if (moved > 0) {
            itemStack.m_41774_(moved);
            container.m_6596_();
        }
    }

    @Inject(method = "getChest", at = @At("RETURN"), cancellable = true)
    private void goetyfocusrevert$wrapItemHandlerContainer(LevelReader world, BlockPos pos,
                                                           CallbackInfoReturnable<Container> cir) {
        if (cir.getReturnValue() != null || world == null || pos == null) {
            return;
        }
        BlockEntity blockEntity = world.m_7702_(pos);
        Container container = ChestCompat.getContainer(blockEntity);
        if (container != null) {
            cir.setReturnValue(container);
        }
    }

    /**
     * 存放目标用 isFull 判断箱子是否还有空间；原版只按到 64 的物品最大堆叠计算，
     * 对堆叠升级后的槽位会误判已满。这里对 IItemHandler 包装容器改用槽位上限模拟。
     */
    @Inject(method = "isFull", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$isFullUpgraded(ItemStack addStack, LevelReader world, BlockPos pos,
                                                 CallbackInfoReturnable<Boolean> cir) {
        if (addStack == null || addStack.m_41619_() || world == null || pos == null) {
            return;
        }
        Boolean canAccept = ChestCompat.upgradedCanAccept(world, pos, addStack);
        if (canAccept != null) {
            cir.setReturnValue(!canAccept);
        }
    }
}
