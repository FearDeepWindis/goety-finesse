package com.goetyfocusrevert.debug;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.Polarice3.Goety.common.network.client.focus.CSwapFocusTwoPacket;
import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.util.EdenStaffCompat;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 只在启动参数带 -Dgoetyfocusrevert.edentest=1 时生效：进入世界 100 tick 后
 * 给玩家发伊甸喵杖和聚晶，验证聚晶交换写入会先 prepare、后 commit 到 AAACat 的存储里，
 * 不会在下一秒被投影刷新覆盖掉。只用于副本测试存档。
 */
@Mod.EventBusSubscriber(modid = GoetyFocusRevert.MODID)
public final class EdenStaffSelfTest {

    private static final Logger LOG = LogManager.getLogger("goetyfocusrevert-edentest");

    private static int ticks = 0;
    private static int stage = 0;
    private static int focusSlot = -1;
    private static boolean done = false;

    private EdenStaffSelfTest() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || done) {
            return;
        }
        if (System.getProperty("goetyfocusrevert.edentest") == null) {
            return;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        java.util.List<ServerPlayer> players = server.m_6846_().m_11314_();
        if (players.isEmpty()) {
            return;
        }
        ticks++;
        if (ticks < 100) {
            return;
        }
        try {
            step(server, players.get(0));
        } catch (Throwable t) {
            LOG.error("[edentest] EXCEPTION", t);
            done = true;
        }
    }

    private static void step(MinecraftServer server, ServerPlayer player) {
        Inventory inventory = player.m_150109_();
        if (stage == 0) {
            LOG.info("[edentest] AAACat available={}", EdenStaffCompat.isAvailable());
            if (!EdenStaffCompat.isAvailable()) {
                LOG.info("[edentest] ABORT: AAACat not loaded");
                done = true;
                return;
            }
            command(server, player, "clear " + player.m_7755_().getString());
            command(server, player, "give " + player.m_7755_().getString() + " aaacat:eden_staff 1");
            command(server, player, "give " + player.m_7755_().getString() + " goety:illusion_focus 1");
            inventory.f_35977_ = 0;
            stage = 1;
            ticks = 0;
            return;
        }
        if (stage == 1) {
            if (ticks < 5) {
                return;
            }
            ItemStack main = player.m_21205_();
            LOG.info("[edentest] after give: main={} projection={} rawSlot0={} slots16-17={} {}",
                    describe(main), EdenStaffCompat.isProjection(main), describe(inventory.m_8020_(0)),
                    describe(inventory.m_8020_(16)), describe(inventory.m_8020_(17)));
            if (!EdenStaffCompat.isProjection(main)) {
                LOG.info("[edentest] ABORT: Eden staff not projected in main hand");
                done = true;
                return;
            }
            focusSlot = indexOfFocus(inventory);
            LOG.info("[edentest] focusSlot={} stack={}", focusSlot,
                    focusSlot >= 0 ? describe(inventory.m_8020_(focusSlot)) : "none");
            if (focusSlot < 0) {
                LOG.info("[edentest] ABORT: no focus in inventory");
                done = true;
                return;
            }
            CSwapFocusTwoPacket.swapFocus(focusSlot, player);
            LOG.info("[edentest] after swap in: viewFocus={} invFocus={}",
                    describe(SoulUsingItemHandler.get(player.m_21205_()).getSlot()),
                    describe(inventory.m_8020_(focusSlot)));
            stage = 2;
            ticks = 0;
            return;
        }
        if (stage == 2) {
            if (ticks < 3) {
                return;
            }
            // 再让 AAACat 自己的 tick 跑过，然后从 stored 重新 prepare，确认写入已落到 stored 而不是只改投影。
            EdenStaffCompat.prepareHands(player);
            ItemStack main = player.m_21205_();
            ItemStack storedFocus = main.m_41619_() ? ItemStack.f_41583_ : SoulUsingItemHandler.get(main).getSlot();
            LOG.info("[edentest] after AAACat refresh: staffFocus={} pass={}",
                    describe(storedFocus), storedFocus.m_41720_() instanceof IFocus);
            CSwapFocusTwoPacket.swapFocus(focusSlot, player);
            LOG.info("[edentest] after swap out: viewFocus={} invFocus={}",
                    describe(SoulUsingItemHandler.get(player.m_21205_()).getSlot()),
                    describe(inventory.m_8020_(focusSlot)));
            stage = 3;
            ticks = 0;
            return;
        }
        if (stage == 3) {
            if (ticks < 3) {
                return;
            }
            EdenStaffCompat.prepareHands(player);
            ItemStack main = player.m_21205_();
            ItemStack storedFocus = main.m_41619_() ? ItemStack.f_41583_ : SoulUsingItemHandler.get(main).getSlot();
            ItemStack invFocus = inventory.m_8020_(focusSlot);
            LOG.info("[edentest] after swap out+refresh: staffFocus={} invFocus={} pass={}",
                    describe(storedFocus), describe(invFocus),
                    storedFocus.m_41619_() && invFocus.m_41720_() instanceof IFocus);
            done = true;
            LOG.info("[edentest] DONE");
        }
    }

    private static int indexOfFocus(Inventory inventory) {
        for (int i = 0; i < inventory.f_35974_.size(); i++) {
            ItemStack stack = inventory.m_8020_(i);
            if (!stack.m_41619_() && stack.m_41720_() instanceof IFocus) {
                return i;
            }
        }
        return -1;
    }

    private static String describe(ItemStack stack) {
        if (stack == null || stack.m_41619_()) {
            return "empty";
        }
        return stack.m_41778_() + " x" + stack.m_41613_();
    }

    private static void command(MinecraftServer server, ServerPlayer player, String command) {
        int rc = server.m_129892_().m_230957_(player.m_20203_(), command);
        LOG.info("[edentest] command '{}' -> rc={}", command, rc);
    }
}
