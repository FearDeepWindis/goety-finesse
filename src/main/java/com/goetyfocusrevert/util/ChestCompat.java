package com.goetyfocusrevert.util;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;

/**
 * 兼容原版 Container 与只暴露 Forge {@code IItemHandler} 的模组容器
 * （例如精妙存储的箱子/木桶）。
 */
public final class ChestCompat {

    private ChestCompat() {
    }

    /**
     * 查询方块实体的物品处理器；没有能力或槽位为空时返回 null。
     */
    public static IItemHandler getItemHandler(BlockEntity blockEntity) {
        if (blockEntity == null) {
            return null;
        }
        try {
            LazyOptional<IItemHandler> optional = ((ICapabilityProvider) blockEntity)
                    .getCapability(ForgeCapabilities.ITEM_HANDLER, null);
            IItemHandler handler = optional.resolve().orElse(null);
            if (handler == null || handler.getSlots() <= 0) {
                return null;
            }
            return handler;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * 把方块实体当成原版 Container：本来就是 Container 的直接返回，
     * 否则用 IItemHandler 包装。
     */
    public static Container getContainer(BlockEntity blockEntity) {
        if (blockEntity == null) {
            return null;
        }
        if (blockEntity instanceof Container container) {
            return container;
        }
        IItemHandler handler = getItemHandler(blockEntity);
        if (handler == null) {
            return null;
        }
        return new ItemHandlerContainer(handler, blockEntity::m_6596_);
    }

    public static boolean hasInventory(BlockEntity blockEntity) {
        if (blockEntity == null) {
            return false;
        }
        return blockEntity instanceof Container || getItemHandler(blockEntity) != null;
    }

    /**
     * 指路石/谕令像的绑定逻辑还要求 {@code instanceof ChestBlockEntity}。
     * 对非原版箱子的可访问库存方块实体返回一个同位置、同方块状态的
     * {@link ChestBlockEntity} 代理（仅用于 instanceof 判定、canOpen 与读取 BlockState，
     * 不会被放进世界），其他方块实体原样返回。
     */
    public static BlockEntity toChestProxy(BlockEntity blockEntity) {
        if (blockEntity == null || blockEntity instanceof ChestBlockEntity || !hasInventory(blockEntity)) {
            return blockEntity;
        }
        return new ChestBlockEntity(blockEntity.m_58899_(), blockEntity.m_58900_());
    }

    /**
     * 把来源物品移入 SimpleContainer。SimpleContainer.addItem 在放置超过 64
     * 的整叠物品时会先整叠放入再截断，导致溢出丢失；这里按单槽上限拆分转移，
     * 只返回实际被接收的数量，调用方据此扣减来源。
     */
    public static int moveInto(SimpleContainer inventory, ItemStack source, int maxAmount) {
        if (inventory == null || source == null || source.m_41619_() || maxAmount <= 0) {
            return 0;
        }
        // SimpleContainer.addItem places a whole stack into the first empty slot
        // and only then clamps it to the container's max stack size. For items
        // whose own max stack size is smaller (tools, armor, ...) that would
        // stuff dozens of items into one slot. Move manually, respecting both
        // the container slot limit and the item's own max stack size.
        int perSlot = stackLimit(inventory, source);
        int wanted = Math.min(maxAmount, source.m_41613_());
        int remaining = wanted;
        int moved = 0;

        for (int slot = 0; slot < inventory.m_6643_() && remaining > 0; ++slot) {
            ItemStack current = inventory.m_8020_(slot);
            if (current.m_41619_() || !ItemStack.m_150942_(current, source)) {
                continue;
            }
            int room = perSlot - current.m_41613_();
            if (room <= 0) {
                continue;
            }
            int add = Math.min(room, remaining);
            current.m_41769_(add);
            remaining -= add;
            moved += add;
        }
        for (int slot = 0; slot < inventory.m_6643_() && remaining > 0; ++slot) {
            if (!inventory.m_8020_(slot).m_41619_()) {
                continue;
            }
            int add = Math.min(perSlot, remaining);
            inventory.m_6836_(slot, source.m_255036_(add));
            remaining -= add;
            moved += add;
        }
        if (moved > 0) {
            inventory.m_6596_();
        }
        return moved;
    }

    /**
     * Number of completely empty slots in a servant's inventory.
     */
    public static int emptySlots(SimpleContainer inventory) {
        if (inventory == null) {
            return 0;
        }
        int empty = 0;
        for (int slot = 0; slot < inventory.m_6643_(); ++slot) {
            if (inventory.m_8020_(slot).m_41619_()) {
                ++empty;
            }
        }
        return empty;
    }

    /**
     * How many items of {@code source} can be added to {@code inventory} while
     * still leaving at least {@code minEmptyAfter} completely empty slots.
     * Used so looters keep room for smelting/crafting outputs instead of
     * filling the whole inventory and deadlocking their crafting goal.
     */
    public static int maxMovable(SimpleContainer inventory, ItemStack source, int maxAmount, int minEmptyAfter) {
        if (inventory == null || source == null || source.m_41619_() || maxAmount <= 0) {
            return 0;
        }
        int empty = emptySlots(inventory);
        int reserve = Math.max(0, minEmptyAfter);
        if (empty < reserve) {
            return 0;
        }
        int perSlot = stackLimit(inventory, source);
        long capacity = (long) perSlot * (empty - reserve);
        for (int slot = 0; slot < inventory.m_6643_(); ++slot) {
            ItemStack current = inventory.m_8020_(slot);
            if (current.m_41619_() || !ItemStack.m_150942_(current, source)) {
                continue;
            }
            int room = perSlot - current.m_41613_();
            if (room > 0) {
                capacity += room;
            }
        }
        int limit = (int) Math.min(Integer.MAX_VALUE, capacity);
        return Math.min(Math.min(maxAmount, source.m_41613_()), limit);
    }

    private static int stackLimit(SimpleContainer inventory, ItemStack stack) {
        return Math.max(1, Math.min(inventory.m_6893_(), stack.m_41741_()));
    }

    /**
     * 往暴露 IItemHandler 的模组容器（精妙存储等）存放物品。合并与空槽都按
     * {@code IItemHandler.getSlotLimit} 判断容量，因此堆叠升级槽（如 128）能真正
     * 继续存入超过 64 的物品。物品不被容器接受时不会扣减来源堆叠。
     */
    public static int storeIntoUpgraded(Container container, ItemStack source, int maxAmount) {
        if (!(container instanceof ItemHandlerContainer wrapped) || source == null
                || source.m_41619_() || maxAmount <= 0) {
            return 0;
        }
        int limit = Math.min(maxAmount, source.m_41613_());
        int moved = 0;
        int slots = wrapped.m_6643_();
        for (int slot = 0; slot < slots && moved < limit; ++slot) {
            ItemStack current = wrapped.m_8020_(slot);
            if (current.m_41619_() || !ItemStack.m_41728_(current, source)) {
                continue;
            }
            int room = wrapped.getSlotLimit(slot) - current.m_41613_();
            if (room <= 0) {
                continue;
            }
            int add = Math.min(room, limit - moved);
            moved += wrapped.insertAt(slot, source.m_255036_(add));
        }
        for (int slot = 0; slot < slots && moved < limit; ++slot) {
            if (!wrapped.m_8020_(slot).m_41619_()) {
                continue;
            }
            int room = wrapped.getSlotLimit(slot);
            int add = Math.min(room, limit - moved);
            if (add <= 0) {
                continue;
            }
            moved += wrapped.insertAt(slot, source.m_255036_(add));
        }
        if (moved > 0) {
            source.m_41774_(moved);
            wrapped.m_6596_();
        }
        return moved;
    }

    /**
     * 对 IItemHandler 包装容器判断是否还能接受至少 1 个 addStack。
     * 非包装容器返回 null，让调用方沿用 Goety 原版 isFull 逻辑。
     */
    public static Boolean upgradedCanAccept(LevelReader world, net.minecraft.core.BlockPos pos, ItemStack addStack) {
        if (world == null || pos == null || addStack == null || addStack.m_41619_()) {
            return null;
        }
        Container container = getContainer(world.m_7702_(pos));
        if (!(container instanceof ItemHandlerContainer wrapped)) {
            return null;
        }
        IItemHandler handler = wrapped.getHandler();
        for (int slot = 0; slot < handler.getSlots(); ++slot) {
            ItemStack probe = addStack.m_41777_();
            if (probe.m_41613_() > 1) {
                probe.m_41764_(1);
            }
            try {
                ItemStack leftover = handler.insertItem(slot, probe, true);
                if (leftover.m_41619_()) {
                    return Boolean.TRUE;
                }
            } catch (Throwable ignored) {
                // 单个槽位模拟失败不影响其他槽位
            }
        }
        return Boolean.FALSE;
    }
}
