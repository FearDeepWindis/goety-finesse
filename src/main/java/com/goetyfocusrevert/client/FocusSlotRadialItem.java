package com.goetyfocusrevert.client;

import com.Polarice3.Goety.client.gui.radial.GenericRadialMenu;
import com.Polarice3.Goety.client.gui.radial.ItemStackRadialMenuItem;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.client.focus.CSwapFocusPacket;
import com.Polarice3.Goety.common.network.client.focus.CSwapFocusTwoPacket;
import com.Polarice3.Goety.utils.WandUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 法术圆盘里的「一格聚晶」。点它 = 把这一格和魔杖内部槽互换（2.5.60.x 的行为）。
 *
 * 聚晶袋里的格子发 {@link CSwapFocusPacket}（走袋），玩家背包里的格子发
 * {@link CSwapFocusTwoPacket}（走背包）。服务端那两个包已经被本模组换回旧版实现。
 */
public class FocusSlotRadialItem extends ItemStackRadialMenuItem {

    private final GenericRadialMenu owner;

    private final boolean fromBag;

    public FocusSlotRadialItem(GenericRadialMenu menu, int slot, ItemStack stack, Component emptyText, boolean fromBag) {
        super(menu, slot, stack, emptyText);
        this.owner = menu;
        this.fromBag = fromBag;
    }

    @Override
    public boolean onClick() {
        Player player = Minecraft.m_91087_().f_91074_;
        if (player == null) {
            return true;
        }
        boolean hasWand = !WandUtil.findWand(player).m_41619_();
        if (!hasWand && getStack().m_41619_()) {
            return true;
        }
        if (this.fromBag) {
            ModNetwork.sendToServer(new CSwapFocusPacket(getSlot()));
        } else {
            ModNetwork.sendToServer(new CSwapFocusTwoPacket(getSlot()));
        }
        this.owner.close();
        return true;
    }
}
