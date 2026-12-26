package com.goetyfocusrevert.menu;

import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.util.EdenStaffCompat;
import com.goetyfocusrevert.util.WandBagStore;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Z-key screen based on the old wand GUI (SoulItemContainer): one slot at the old focus position,
 * but it holds a Focus Bag / Focus Pack item instead of a focus. Whatever is placed in the slot is
 * written straight into the held wand's own NBT, and taking the bag out removes it from the wand.
 */
public class WandBagMenu extends AbstractContainerMenu {

    private final ItemStack wand;
    private final SimpleContainer bagContainer;

    public static WandBagMenu createClientSide(int id, Inventory inventory, FriendlyByteBuf buffer) {
        return new WandBagMenu(id, inventory, ItemStack.f_41583_, false);
    }

    public WandBagMenu(int id, Inventory inventory, ItemStack wand) {
        this(id, inventory, wand, true);
    }

    private WandBagMenu(int id, Inventory inventory, ItemStack wand, boolean server) {
        super(ModMenuTypes.WAND_BAG.get(), id);
        this.wand = wand;
        this.bagContainer = new SimpleContainer(1);
        if (server && wand != null && !wand.m_41619_()) {
            final Player owner = inventory.f_35978_;
            ItemStack stored = WandBagStore.getBag(wand);
            if (!stored.m_41619_()) {
                this.bagContainer.m_6836_(0, stored);
            }
            this.bagContainer.m_19164_((container) -> {
                ItemStack bag = container.m_8020_(0);
                EdenStaffCompat.withWrite(owner, wand, () -> {
                    if (bag.m_41619_()) {
                        WandBagStore.removeBag(wand);
                    } else if (WandBagStore.isBagItem(bag)) {
                        try {
                            WandBagStore.writeBag(wand, bag, FocusBagItemHandler.get(bag));
                        } catch (Throwable t) {
                            GoetyFocusRevert.LOGGER.error("[goetyfocusrevert] failed to store focus bag into wand", t);
                        }
                    }
                });
            });
        }
        this.m_38897_(new Slot(this.bagContainer, 0, 80, 35) {
            @Override
            public boolean m_5857_(ItemStack stack) {
                return WandBagStore.isBagItem(stack);
            }

            @Override
            public int m_6641_() {
                return 1;
            }
        });
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.m_38897_(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.m_38897_(new Slot(inventory, col, 8 + col * 18, 142));
        }
    }

    @Override
    public ItemStack m_7648_(Player player, int index) {
        ItemStack itemstack = ItemStack.f_41583_;
        Slot slot = this.f_38839_.get(index);
        if (slot != null && slot.m_6657_()) {
            ItemStack itemstack1 = slot.m_7993_();
            itemstack = itemstack1.m_41777_();
            if (index == 0) {
                if (!this.m_38903_(itemstack1, 1, 37, true)) {
                    return ItemStack.f_41583_;
                }
                slot.m_40234_(itemstack1, itemstack);
            } else {
                if (this.m_38903_(itemstack1, 0, 1, false)) {
                    return ItemStack.f_41583_;
                }
                if (index >= 1 && index < 28 ? !this.m_38903_(itemstack1, 28, 37, false)
                        : (index >= 28 && index < 37 ? !this.m_38903_(itemstack1, 1, 28, false)
                        : !this.m_38903_(itemstack1, 1, 37, false))) {
                    return ItemStack.f_41583_;
                }
            }
            if (itemstack1.m_41619_()) {
                slot.m_5852_(ItemStack.f_41583_);
            } else {
                slot.m_6654_();
            }
            if (itemstack1.m_41613_() == itemstack.m_41613_()) {
                return ItemStack.f_41583_;
            }
            slot.m_142406_(player, itemstack1);
        }
        return itemstack;
    }

    @Override
    public boolean m_6875_(Player player) {
        return (player.m_21205_() == this.wand || player.m_21206_() == this.wand) && !this.wand.m_41619_();
    }

    /** Used by the self-test hook to simulate putting a bag into the storage slot. */
    public void setBagSlot(ItemStack stack) {
        this.bagContainer.m_6836_(0, stack == null ? ItemStack.f_41583_ : stack);
    }

    public ItemStack getBagSlot() {
        return this.bagContainer.m_8020_(0);
    }
}
