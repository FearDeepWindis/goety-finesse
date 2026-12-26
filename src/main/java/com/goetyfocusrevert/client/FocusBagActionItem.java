package com.goetyfocusrevert.client;

import com.Polarice3.Goety.client.gui.radial.GenericRadialMenu;
import com.Polarice3.Goety.client.gui.radial.TextRadialMenuItem;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.client.focus.CAddFocusToBagPacket;
import com.Polarice3.Goety.common.network.client.focus.CAddFocusToInventoryPacket;
import com.Polarice3.Goety.utils.WandUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * 法术圆盘上 2.5.60.x 的「放入聚晶袋 / 提取」两个文字按钮。
 *
 * 新版把这两个按钮隐藏了、并把两个包都改成 FocusReservation.releaseHeld，
 * 于是「从魔杖里取出聚晶」这件事在圆盘上彻底消失。这类把旧按钮找回来，
 * 服务端那两个包的旧实现由 CAddFocusToBagPacketMixin / CAddFocusToInventoryPacketMixin 恢复。
 */
public class FocusBagActionItem extends TextRadialMenuItem {

    private final GenericRadialMenu owner;

    private final boolean toInventory;

    /**
     * @param toInventory true = 「提取」（魔杖里的聚晶放进背包空格）；false = 「放入聚晶袋」
     */
    public FocusBagActionItem(GenericRadialMenu menu, Component text, boolean toInventory) {
        super(menu, text);
        this.owner = menu;
        this.toInventory = toInventory;
    }

    @Override
    public boolean onClick() {
        Player player = Minecraft.m_91087_().f_91074_;
        if (player == null) {
            return true;
        }
        if (this.toInventory) {
            if (!WandUtil.findFocus(player).m_41619_()) {
                ModNetwork.sendToServer(new CAddFocusToInventoryPacket());
            }
        } else {
            if (!WandUtil.findWand(player).m_41619_() && !WandUtil.findFocus(player).m_41619_()) {
                ModNetwork.sendToServer(new CAddFocusToBagPacket());
            }
        }
        this.owner.close();
        return true;
    }
}
