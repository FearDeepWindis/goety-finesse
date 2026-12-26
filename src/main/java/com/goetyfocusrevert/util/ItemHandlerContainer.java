package com.goetyfocusrevert.util;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 把 Forge 的 {@link IItemHandler} 包装成原版 {@link Container}，
 * 让 Goety 的灾厄仆从能够把精妙存储等模组容器当成普通箱子使用。
 *
 * <p>Goety 的搜刮/存放代码会对 {@code getItem} 返回的 ItemStack 做原地增删，
 * 再调用 {@code setChanged()}。这里记录每次返回的栈，在 {@code setChanged()}
 * 时把变化写回 IItemHandler，兼容返回内部栈或返回副本两种实现。</p>
 */
public final class ItemHandlerContainer implements Container {

    private static final Logger LOG = LogManager.getLogger("goetyfocusrevert-chestwrap");

    private final IItemHandler handler;
    private final Runnable onChanged;
    private final ItemStack[] lastReturned;
    private final int[] lastReturnedCount;

    public ItemHandlerContainer(IItemHandler handler, Runnable onChanged) {
        this.handler = handler;
        this.onChanged = onChanged;
        this.lastReturned = new ItemStack[handler.getSlots()];
        this.lastReturnedCount = new int[handler.getSlots()];
    }

    private int slots() {
        return handler.getSlots();
    }

    @Override
    public int m_6643_() {
        return slots();
    }

    @Override
    public boolean m_7983_() {
        for (int i = 0; i < slots(); ++i) {
            if (!handler.getStackInSlot(i).m_41619_()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack m_8020_(int slot) {
        if (slot < 0 || slot >= slots()) {
            return ItemStack.f_41583_;
        }
        ItemStack stack = handler.getStackInSlot(slot);
        lastReturned[slot] = stack;
        lastReturnedCount[slot] = stack.m_41613_();
        return stack;
    }

    @Override
    public ItemStack m_7407_(int slot, int amount) {
        if (slot < 0 || slot >= slots() || amount <= 0) {
            return ItemStack.f_41583_;
        }
        if (handler.getStackInSlot(slot).m_41619_()) {
            return ItemStack.f_41583_;
        }
        ItemStack extracted = handler.extractItem(slot, amount, false);
        if (!extracted.m_41619_()) {
            lastReturned[slot] = null;
            onChanged.run();
        }
        return extracted;
    }

    @Override
    public ItemStack m_8016_(int slot) {
        if (slot < 0 || slot >= slots()) {
            return ItemStack.f_41583_;
        }
        ItemStack current = handler.getStackInSlot(slot);
        if (current.m_41619_()) {
            return ItemStack.f_41583_;
        }
        ItemStack extracted = handler.extractItem(slot, current.m_41613_(), false);
        if (!extracted.m_41619_()) {
            lastReturned[slot] = null;
        }
        return extracted;
    }

    @Override
    public void m_6836_(int slot, ItemStack stack) {
        if (slot < 0 || slot >= slots()) {
            return;
        }
        ItemStack copy = stack == null || stack.m_41619_() ? ItemStack.f_41583_ : stack.m_41777_();
        if (handler instanceof IItemHandlerModifiable modifiable) {
            modifiable.setStackInSlot(slot, copy);
        } else {
            ItemStack existing = handler.getStackInSlot(slot);
            if (!existing.m_41619_()) {
                handler.extractItem(slot, existing.m_41613_(), false);
            }
            if (!copy.m_41619_()) {
                handler.insertItem(slot, copy, false);
            }
        }
        lastReturned[slot] = null;
        onChanged.run();
    }

    @Override
    public void m_6596_() {
        boolean debug = Boolean.getBoolean("goetyfocusrevert.chestdebug");
        for (int i = 0; i < slots(); ++i) {
            ItemStack returned = lastReturned[i];
            if (returned == null) {
                continue;
            }
            lastReturned[i] = null;
            ItemStack current = handler.getStackInSlot(i);
            boolean changed = returned.m_41613_() != lastReturnedCount[i]
                    || !ItemStack.m_41728_(returned, current);
            if (debug) {
                LOG.info("[chestwrap] flush slot={} lastCount={} returned={} current={} changed={}",
                        i, lastReturnedCount[i], returned.m_41613_(), current.m_41613_(), changed);
            }
            if (!changed) {
                continue;
            }
            if (handler instanceof IItemHandlerModifiable modifiable) {
                modifiable.setStackInSlot(i, returned.m_41777_());
                if (debug) {
                    LOG.info("[chestwrap] wrote slot={} -> count={}", i, handler.getStackInSlot(i).m_41613_());
                }
            } else {
                if (!current.m_41619_()) {
                    handler.extractItem(i, current.m_41613_(), false);
                }
                if (!returned.m_41619_()) {
                    handler.insertItem(i, returned.m_41777_(), false);
                }
                if (debug) {
                    LOG.info("[chestwrap] wrote(non-mod) slot={} -> count={}", i, handler.getStackInSlot(i).m_41613_());
                }
            }
        }
        onChanged.run();
    }

    @Override
    public boolean m_6542_(Player player) {
        return true;
    }

    public IItemHandler getHandler() {
        return this.handler;
    }

    public int getSlotLimit(int slot) {
        if (slot < 0 || slot >= slots()) {
            return 0;
        }
        return Math.max(1, this.handler.getSlotLimit(slot));
    }

    /**
     * 直接通过 IItemHandler 往指定槽位插入物品，尊重堆叠升级后的槽位上限，
     * 并清除该槽位待回写的 {@code getItem} 快照，避免后续 setChanged 覆盖。
     */
    public int insertAt(int slot, ItemStack stack) {
        if (slot < 0 || slot >= slots() || stack == null || stack.m_41619_()) {
            return 0;
        }
        int amount = stack.m_41613_();
        ItemStack leftover = this.handler.insertItem(slot, stack.m_41777_(), false);
        int inserted = amount - leftover.m_41613_();
        if (inserted > 0) {
            this.lastReturned[slot] = null;
            this.onChanged.run();
        }
        return inserted;
    }

    @Override
    public void m_6211_() {
        for (int i = 0; i < slots(); ++i) {
            ItemStack current = handler.getStackInSlot(i);
            if (!current.m_41619_()) {
                if (handler instanceof IItemHandlerModifiable modifiable) {
                    modifiable.setStackInSlot(i, ItemStack.f_41583_);
                } else {
                    handler.extractItem(i, current.m_41613_(), false);
                }
            }
            lastReturned[i] = null;
        }
        onChanged.run();
    }
}
