package com.goetyfocusrevert.util;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.Predicate;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

/**
 * Reflection-only helpers for Goety Ominous piglin goals. Kept free of
 * compile-time references to the optional mod so Goety Finesse still loads
 * (and builds) without it.
 */
public final class OminousPiglinCompat {

    private OminousPiglinCompat() {
    }

    /**
     * Replace a PiglinChestGoal subclass's "take the whole stack" chest
     * interaction with chunked transfers that do not lose overflow.
     *
     * @return true if the interaction was fully handled and the original method
     *         should be cancelled; false to let the original run.
     */
    public static boolean takeAllFromChest(Object goal, Container container) {
        if (goal == null || container == null) {
            return false;
        }
        try {
            Object piglin = publicField(goal.getClass(), "piglin").get(goal);
            Object predicateValue = publicField(goal.getClass(), "chestPredicate").get(goal);
            if (!(predicateValue instanceof Predicate<?>)) {
                return false;
            }
            @SuppressWarnings("unchecked")
            Predicate<ItemStack> predicate = (Predicate<ItemStack>) predicateValue;

            Method getInventory = piglin.getClass().getMethod("m_35311_");
            Object inventoryValue = getInventory.invoke(piglin);
            if (!(inventoryValue instanceof SimpleContainer inventory)) {
                return false;
            }

            boolean changed = false;
            int slots = container.m_6643_();
            for (int i = 0; i < slots; ++i) {
                ItemStack stack = container.m_8020_(i);
                if (stack == null || stack.m_41619_() || !predicate.test(stack)) {
                    continue;
                }
                int wanted = Math.min(stack.m_41613_(), stack.m_41741_());
                // PiglinForger's inventory is tiny (8 slots) and its SmeltingGoal
                // drops output if it cannot be added, so always keep one empty
                // slot for smelted products.
                int take = Math.min(wanted, ChestCompat.maxMovable(inventory, stack, wanted, 1));
                if (take <= 0) {
                    continue;
                }
                int moved = ChestCompat.moveInto(inventory, stack, take);
                if (moved > 0) {
                    stack.m_41774_(moved);
                    changed = true;
                }
            }
            if (changed) {
                container.m_6596_();
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Field publicField(Class<?> type, String name) throws NoSuchFieldException {
        return type.getField(name);
    }
}
