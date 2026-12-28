package com.goetyfocusrevert.client;

import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.magic.TaglockKit;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws the hunt countdown, wight location hints and Taglock Kit target HUD above the hotbar.
 * Hunt/wight alerts are only shown while the player wears the Alarming Charm.
 */
public final class AlertOverlay implements IGuiOverlay {

    public static final AlertOverlay INSTANCE = new AlertOverlay();

    private AlertOverlay() {
    }

    @Override
    public void render(net.minecraftforge.client.gui.overlay.ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
        Minecraft minecraft = Minecraft.m_91087_();
        Player player = minecraft.f_91074_;
        if (player == null) {
            return;
        }
        boolean wearingCharm;
        try {
            wearingCharm = CuriosFinder.hasCurio(player, ModItems.ALARMING_CHARM.get());
        } catch (Throwable ignored) {
            // The server only sends charm alerts to players wearing the charm; if the client-side
            // Curios lookup is unavailable, keep those alerts visible instead of hiding them.
            wearingCharm = true;
        }
        List<Component> lines = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        if (wearingCharm) {
            if (GoetyFocusRevertConfig.ALERTS_ENABLE_HUNT_WARNING.get()) {
                int hunt = ClientAlertState.getHuntRemainingTicks();
                if (hunt > 0) {
                    int seconds = (hunt + 19) / 20;
                    String time = String.format("%d:%02d", seconds / 60, seconds % 60);
                    lines.add(Component.m_237110_("hud.goety_finesse.hunt_warning", time));
                    colors.add(0xFF5555);
                }
            }
            if (GoetyFocusRevertConfig.ALERTS_ENABLE_WIGHT_HINT.get()) {
                for (ClientAlertState.WightHint hint : ClientAlertState.getWightHints()) {
                    int x = (int) Math.floor(hint.x);
                    int y = (int) Math.floor(hint.y);
                    int z = (int) Math.floor(hint.z);
                    double dx = hint.x - player.m_20185_();
                    double dy = hint.y - player.m_20186_();
                    double dz = hint.z - player.m_20189_();
                    int distance = (int) Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz));
                    lines.add(Component.m_237110_("hud.goety_finesse.wight_hint", x, y, z, distance));
                    colors.add(0xFFAA00);
                }
            }
        }
        if (GoetyFocusRevertConfig.VOODOO_SHOW_HUD.get()
                && ClientAlertState.getVoodooRemainingTicks() > 0 && isHoldingBoundDoll(player)) {
            if (ClientAlertState.hasVoodooPosition()) {
                int x = (int) Math.floor(ClientAlertState.getVoodooX());
                int y = (int) Math.floor(ClientAlertState.getVoodooY());
                int z = (int) Math.floor(ClientAlertState.getVoodooZ());
                if (ClientAlertState.isVoodooSameDimension()) {
                    double dx = ClientAlertState.getVoodooX() - player.m_20185_();
                    double dy = ClientAlertState.getVoodooY() - player.m_20186_();
                    double dz = ClientAlertState.getVoodooZ() - player.m_20189_();
                    int distance = (int) Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz));
                    lines.add(Component.m_237110_("hud.goety_finesse.voodoo_target",
                            ClientAlertState.getVoodooName(), x, y, z, distance));
                } else {
                    lines.add(Component.m_237110_("hud.goety_finesse.voodoo_target_dimension",
                            ClientAlertState.getVoodooName(), ClientAlertState.getVoodooDimension(), x, y, z));
                }
            } else if (ClientAlertState.getVoodooName().isEmpty()) {
                lines.add(Component.m_237115_("hud.goety_finesse.voodoo_unloaded"));
            } else {
                lines.add(Component.m_237110_("hud.goety_finesse.voodoo_unloaded_named",
                        ClientAlertState.getVoodooName()));
            }
            colors.add(0xD070FF);
        }
        if (lines.isEmpty()) {
            return;
        }
        Font font = minecraft.f_91062_;
        int lineHeight = 10;
        int y = screenHeight - 59 - (lines.size() - 1) * lineHeight;
        for (int i = 0; i < lines.size(); ++i) {
            graphics.m_280653_(font, lines.get(i), screenWidth / 2, y + i * lineHeight, colors.get(i));
        }
    }

    private static boolean isHoldingBoundDoll(Player player) {
        ItemStack main = player.m_21205_();
        if (main.m_41720_() instanceof TaglockKit && TaglockKit.hasEntity(main)) {
            return true;
        }
        ItemStack off = player.m_21206_();
        return off.m_41720_() instanceof TaglockKit && TaglockKit.hasEntity(off);
    }
}
