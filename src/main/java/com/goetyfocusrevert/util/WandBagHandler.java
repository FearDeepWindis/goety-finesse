package com.goetyfocusrevert.util;

import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * FocusBagItemHandler that writes every change straight back into the wand's NBT,
 * because the bag lives inside the wand instead of being an inventory item.
 */
public class WandBagHandler extends FocusBagItemHandler {

    private final ItemStack wand;
    private final ItemStack bag;
    private final Player owner;

    public WandBagHandler(ItemStack bag, ItemStack wand, CompoundTag items, Player owner) {
        super(bag, WandBagStore.bagSize(bag));
        this.bag = bag;
        this.wand = wand;
        this.owner = owner;
        if (items != null) {
            this.deserializeNBT(items);
        }
    }

    private void markDirty(int slot) {
        super.onContentsChanged(slot);
    }

    @Override
    protected void onContentsChanged(int slot) {
        if (this.owner != null) {
            EdenStaffCompat.withWrite(this.owner, this.wand, () -> {
                this.markDirty(slot);
                WandBagStore.writeBag(this.wand, this.bag, this.serializeNBT());
            });
        } else {
            this.markDirty(slot);
            WandBagStore.writeBag(this.wand, this.bag, this.serializeNBT());
        }
    }
}
