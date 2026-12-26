package com.goetyfocusrevert.util;

import com.Polarice3.Goety.api.items.magic.IWand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 找魔杖：先主手、再副手，最后翻物品栏（跳过指定的一格）。
 *
 * Goety 自带的 {@code WandUtil.findWand} 只看两只手；我们按 Z 交换聚晶时，
 * 玩家手里拿的往往是聚晶而不是魔杖，所以必须能翻到背包里的魔杖。
 */
public final class WandFinder {

    private WandFinder() {
    }

    public static ItemStack find(Player player, int excludeSlot) {
        if (player == null) {
            return ItemStack.f_41583_;
        }
        if (player.m_21205_().m_41720_() instanceof IWand) {
            return player.m_21205_();
        }
        if (player.m_21206_().m_41720_() instanceof IWand) {
            return player.m_21206_();
        }
        Inventory inventory = player.m_150109_();
        for (int i = 0; i < inventory.f_35974_.size(); i++) {
            if (i == excludeSlot) {
                continue;
            }
            ItemStack stack = inventory.m_8020_(i);
            if (!stack.m_41619_() && stack.m_41720_() instanceof IWand) {
                return stack;
            }
        }
        return ItemStack.f_41583_;
    }

    public static String describe(ItemStack stack) {
        if (stack == null || stack.m_41619_()) {
            return "empty";
        }
        return stack.m_41720_() + " x" + stack.m_41613_();
    }
}
