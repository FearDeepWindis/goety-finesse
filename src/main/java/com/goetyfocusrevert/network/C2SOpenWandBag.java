package com.goetyfocusrevert.network;

import com.Polarice3.Goety.utils.WandUtil;
import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.menu.WandBagMenu;
import com.goetyfocusrevert.util.EdenStaffCompat;
import com.goetyfocusrevert.util.WandFinder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkHooks;

/**
 * Z key: opens the "储存聚晶包" screen for the wand currently in the player's hand.
 * The screen has one slot (at the old wand-focus position) that holds a Focus Bag / Focus Pack item;
 * putting a bag in the slot stores it in that wand, taking it out removes it.
 */
public class C2SOpenWandBag {

    public C2SOpenWandBag() {
    }

    public static void encode(C2SOpenWandBag msg, FriendlyByteBuf buffer) {
    }

    public static C2SOpenWandBag decode(FriendlyByteBuf buffer) {
        return new C2SOpenWandBag();
    }

    private static long lastHandled = 0L;

    public static void handle(ServerPlayer player) {
        if (player == null || !player.m_6084_()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastHandled < 150L) {
            return;
        }
        lastHandled = now;
        try {
            EdenStaffCompat.prepareHands(player);
            ItemStack wand = WandUtil.findWand(player);
            if (wand.m_41619_()) {
                player.m_213846_(Component.m_237115_("message.goety_finesse.no_wand"));
                return;
            }
            if (!EdenStaffCompat.canEdit(player, wand)) {
                player.m_213846_(Component.m_237115_("message.goety_finesse.failed"));
                return;
            }
            EdenStaffCompat.prepare(player, wand);
            Component title = Component.m_237115_("container.goety_finesse.storage");
            SimpleMenuProvider provider = new SimpleMenuProvider(
                    (id, inventory, p) -> new WandBagMenu(id, inventory, wand), title);
            NetworkHooks.openScreen(player, provider, buffer -> {});
            GoetyFocusRevert.LOGGER.info("[goetyfocusrevert] Z: opened wand bag storage for wand {}",
                    WandFinder.describe(wand));
        } catch (Throwable t) {
            GoetyFocusRevert.LOGGER.error("[goetyfocusrevert] Z: failed to open wand bag storage", t);
            player.m_213846_(Component.m_237115_("message.goety_finesse.failed"));
        }
    }
}
