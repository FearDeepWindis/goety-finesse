package com.goetyfocusrevert.capability;

import com.Polarice3.Goety.common.blocks.entities.NecroBrazierBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

/**
 * Hopper-safe item handler for Goety's Necro Brazier.
 *
 * <p>Goety exposes the brazier's 5-slot SimpleContainer through a Forge
 * {@code InvWrapper}. Each slot only accepts one item and {@code canAccept}
 * rejects any item that already exists in another slot. Because
 * {@code InventoryHelper.insertIntoInventory} simulates slot by slot without
 * mutating the handler, that wrapper predicts that several slots (and thus
 * several items) can accept the same stack, while the real insertion fills
 * only the first slot and rejects the rest. Sophisticated Storage's hopper
 * upgrade extracts the simulated amount and discards the remainder returned
 * by the real insertion, destroying the items.</p>
 *
 * <p>This handler models the real first-empty-slot behavior during simulation
 * (one item per insertion, matching the actual single-slot accept) and inserts
 * directly via the container, so simulate and execute agree exactly.</p>
 */
public final class NecroBrazierItemHandler implements IItemHandler {

    private final NecroBrazierBlockEntity brazier;

    public NecroBrazierItemHandler(NecroBrazierBlockEntity brazier) {
        this.brazier = brazier;
    }

    @Override
    public int getSlots() {
        return this.brazier.getContainer().m_6643_();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        if (slot < 0 || slot >= this.getSlots()) {
            return ItemStack.f_41583_;
        }
        return this.brazier.getContainer().m_8020_(slot);
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return slot >= 0
                && slot < this.getSlots()
                && !stack.m_41619_()
                && this.brazier.canAccept(slot, stack);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.m_41619_() || slot < 0 || slot >= this.getSlots()) {
            return stack;
        }
        if (!this.isItemValid(slot, stack)) {
            return stack;
        }
        // Real insertion walks slots from 0 upwards and stops once a slot accepts;
        // after one item is inserted, canAccept rejects every later slot because the
        // same item is already present. Predict only that first empty slot.
        if (slot != this.firstEmptySlot()) {
            return stack;
        }
        if (simulate) {
            return remainingAfterOne(stack);
        }
        ItemStack one = stack.m_41777_();
        one.m_41764_(1);
        this.brazier.getContainer().m_6836_(slot, one);
        return remainingAfterOne(stack);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return ItemStack.f_41583_;
    }

    private int firstEmptySlot() {
        for (int slot = 0; slot < this.getSlots(); ++slot) {
            if (this.brazier.getContainer().m_8020_(slot).m_41619_()) {
                return slot;
            }
        }
        return -1;
    }

    private static ItemStack remainingAfterOne(ItemStack stack) {
        int count = stack.m_41613_() - 1;
        if (count <= 0) {
            return ItemStack.f_41583_;
        }
        ItemStack remainder = stack.m_41777_();
        remainder.m_41764_(count);
        return remainder;
    }
}
