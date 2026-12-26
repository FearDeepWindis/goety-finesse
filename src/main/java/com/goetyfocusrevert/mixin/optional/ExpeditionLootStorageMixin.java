package com.goetyfocusrevert.mixin.optional;

import com.goetyfocusrevert.util.ChestCompat;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * {@code ExpeditionLootStorage.hasRoom} only checks {@code instanceof Container}.
 * Add a fallback that accepts modded inventories exposing a Forge item handler.
 */
@Mixin(targets = "com.qiuyue.goetyominous.common.explore.ExpeditionLootStorage")
public abstract class ExpeditionLootStorageMixin {

    @Inject(method = "hasRoom", at = @At("RETURN"), cancellable = true)
    private static void goetyfocusrevert$hasRoomModded(Level level, BlockPos pos, List<ItemStack> loot,
                                                       CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() || level == null || pos == null || loot == null) {
            return;
        }
        Container container = ChestCompat.getContainer(level.m_7702_(pos));
        if (container == null) {
            return;
        }
        for (ItemStack stack : loot) {
            if (stack == null || stack.m_41619_()) {
                continue;
            }
            if (goetyfocusrevert$canInsert(container, stack)) {
                cir.setReturnValue(true);
                return;
            }
        }
    }

    private static boolean goetyfocusrevert$canInsert(Container container, ItemStack stack) {
        for (int i = 0; i < container.m_6643_(); ++i) {
            ItemStack existing = container.m_8020_(i);
            if (existing.m_41619_()) {
                return true;
            }
            if (!ItemStack.m_150942_(existing, stack)) {
                continue;
            }
            int capacity = Math.min(existing.m_41741_(), container.m_6893_()) - existing.m_41613_();
            if (capacity > 0) {
                return true;
            }
        }
        return false;
    }
}
