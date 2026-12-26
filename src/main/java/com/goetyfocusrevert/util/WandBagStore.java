package com.goetyfocusrevert.util;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.client.inventory.container.FocusBagContainer;
import com.Polarice3.Goety.client.inventory.container.FocusPackContainer;
import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import com.Polarice3.Goety.common.items.magic.FocusBag;
import com.Polarice3.Goety.common.items.magic.FocusPack;
import com.Polarice3.Goety.utils.WandUtil;
import com.goetyfocusrevert.GoetyFocusRevert;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkHooks;

/**
 * Stores one FocusBag / FocusPack ItemStack inside a wand's own NBT.
 *
 * Layout under KEY:
 *   "Stack" : serialized bag ItemStack (ForgeCaps stripped; count forced to 1)
 *   "Items" : FocusBagItemHandler#serializeNBT() with the bag contents
 */
public final class WandBagStore {

    public static final String KEY = "GoetyFocusRevertFocusBag";
    private static final String TAG_STACK = "Stack";
    private static final String TAG_ITEMS = "Items";

    private WandBagStore() {
    }

    public static boolean isBagItem(ItemStack stack) {
        return stack != null && !stack.m_41619_() && stack.m_41720_() instanceof FocusBag;
    }

    public static int bagSize(ItemStack bag) {
        return bag.m_41720_() instanceof FocusPack ? 21 : 11;
    }

    private static CompoundTag data(ItemStack wand) {
        if (wand == null || wand.m_41619_()) {
            return null;
        }
        CompoundTag tag = wand.m_41783_();
        if (tag == null || !tag.m_128441_(KEY)) {
            return null;
        }
        return tag.m_128469_(KEY);
    }

    public static boolean hasStoredBag(ItemStack wand) {
        return wand != null && !wand.m_41619_()
                && wand.m_41720_() instanceof IWand
                && wand.m_41783_() != null
                && wand.m_41783_().m_128441_(KEY);
    }

    /** Returns a fresh ItemStack for the bag stored in the wand (capability contents restored), or EMPTY. */
    public static ItemStack getBag(ItemStack wand) {
        CompoundTag data = data(wand);
        if (data == null || !data.m_128441_(TAG_STACK)) {
            return ItemStack.f_41583_;
        }
        ItemStack bag = ItemStack.m_41712_(data.m_128469_(TAG_STACK));
        if (bag.m_41619_() || !(bag.m_41720_() instanceof FocusBag)) {
            return ItemStack.f_41583_;
        }
        if (data.m_128441_(TAG_ITEMS)) {
            try {
                FocusBagItemHandler handler = FocusBagItemHandler.get(bag);
                handler.deserializeNBT(data.m_128469_(TAG_ITEMS));
            } catch (Throwable t) {
                GoetyFocusRevert.LOGGER.error("[goetyfocusrevert] failed to read stored focus bag", t);
                return ItemStack.f_41583_;
            }
        }
        return bag;
    }

    public static void writeBag(ItemStack wand, ItemStack bag, CompoundTag items) {
        if (wand == null || wand.m_41619_() || !(wand.m_41720_() instanceof IWand)) {
            return;
        }
        if (bag == null || bag.m_41619_() || !(bag.m_41720_() instanceof FocusBag)) {
            return;
        }
        CompoundTag stackTag = bag.m_41739_(new CompoundTag());
        stackTag.m_128473_("ForgeCaps");
        stackTag.m_128344_("Count", (byte) 1);
        CompoundTag data = new CompoundTag();
        data.m_128365_(TAG_STACK, stackTag);
        data.m_128365_(TAG_ITEMS, items == null ? new CompoundTag() : items);
        wand.m_41784_().m_128365_(KEY, data);
    }

    public static void writeBag(ItemStack wand, ItemStack bag, FocusBagItemHandler handler) {
        writeBag(wand, bag, handler == null ? new CompoundTag() : handler.serializeNBT());
    }

    /** Removes stored bag data from the wand and returns the bag ItemStack. */
    public static ItemStack removeBag(ItemStack wand) {
        if (wand == null || wand.m_41619_() || !(wand.m_41720_() instanceof IWand)) {
            return ItemStack.f_41583_;
        }
        ItemStack bag = getBag(wand);
        CompoundTag tag = wand.m_41783_();
        if (tag != null) {
            tag.m_128473_(KEY);
        }
        return bag;
    }

    /**
     * The wand currently held by the player (main hand, or off hand; other mods' WandUtil mixins
     * may also map this to a wand selected inside a staff), but only when it holds a stored bag.
     * Inventory wands deliberately do NOT count: each wand uses its own bag.
     */
    public static ItemStack findHeldWandWithBag(Player player) {
        if (player == null) {
            return ItemStack.f_41583_;
        }
        ItemStack wand = WandUtil.findWand(player);
        if (wand.m_41619_() || !hasStoredBag(wand)) {
            return ItemStack.f_41583_;
        }
        return getBag(wand).m_41619_() ? ItemStack.f_41583_ : wand;
    }

    /** Bag stored in the currently held wand that wins the focus-bag lookup, or EMPTY. */
    public static ItemStack findBagInWand(Player player) {
        ItemStack wand = findHeldWandWithBag(player);
        if (wand.m_41619_()) {
            return ItemStack.f_41583_;
        }
        return getBag(wand);
    }

    /**
     * Called by Goety packet mixins after they modified the bag's capability handler.
     * Only writes back when the player still carries a wand that holds a stored bag.
     */
    public static void saveBack(Player player, ItemStack bag) {
        if (player == null || bag == null || bag.m_41619_()) {
            return;
        }
        ItemStack wand = findHeldWandWithBag(player);
        if (wand.m_41619_()) {
            return;
        }
        FocusBagItemHandler handler;
        try {
            handler = FocusBagItemHandler.get(bag);
        } catch (Throwable t) {
            GoetyFocusRevert.LOGGER.error("[goetyfocusrevert] failed to save focus bag back to wand", t);
            return;
        }
        writeBag(wand, bag, handler);
    }

    public static boolean openBag(ServerPlayer player, ItemStack wand) {
        ItemStack bag = getBag(wand);
        if (bag.m_41619_() || !(bag.m_41720_() instanceof FocusBag)) {
            return false;
        }
        FocusBagItemHandler capability = FocusBagItemHandler.get(bag);
        WandBagHandler handler = new WandBagHandler(bag, wand, capability.serializeNBT(), player);
        Component title = Component.m_237115_(bag.m_41778_());
        SimpleMenuProvider provider = new SimpleMenuProvider((id, inv, p) -> {
            AbstractContainerMenu menu;
            if (bag.m_41720_() instanceof FocusPack) {
                menu = new FocusPackContainer(id, inv, handler, bag);
            } else {
                menu = new FocusBagContainer(id, inv, handler, bag);
            }
            return menu;
        }, title);
        NetworkHooks.openScreen(player, provider, buffer -> {});
        GoetyFocusRevert.LOGGER.info("[goetyfocusrevert] Z: opened wand-stored focus bag ({} slots) from wand {}",
                handler.getSlots(), WandFinder.describe(wand));
        return true;
    }
}
