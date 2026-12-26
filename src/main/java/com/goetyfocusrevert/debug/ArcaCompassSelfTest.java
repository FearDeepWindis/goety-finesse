package com.goetyfocusrevert.debug;

import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.utils.SEHelper;
import com.goetyfocusrevert.util.ArcaReviveHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Self-test for the Arca Compass revive point and "return to last Arca pull" position.
 * Enabled with -Dgoetyfocusrevert.arcatest=1.
 */
@Mod.EventBusSubscriber(modid = com.goetyfocusrevert.GoetyFocusRevert.MODID)
public final class ArcaCompassSelfTest {

    private static final Logger LOGGER = LogManager.getLogger("goetyfocusrevert");
    private static final boolean ENABLED = System.getProperty("goetyfocusrevert.arcatest") != null;
    private static int ticks;
    private static int phase;
    private static double startX;
    private static double startY;
    private static double startZ;
    private static BlockPos targetAnchor;
    private static double afterPullX;
    private static double afterPullY;
    private static double afterPullZ;

    private ArcaCompassSelfTest() {
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (!ENABLED || event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) {
            return;
        }
        ServerPlayer player = null;
        for (ServerPlayer candidate : level.m_6907_()) {
            if (candidate.m_6084_()) {
                player = candidate;
                break;
            }
        }
        if (player == null) {
            return;
        }
        ticks++;
        if (phase == 0 && ticks >= 100) {
            phase = 1;
            setup(level, player);
        } else if (phase == 1 && ticks >= 130) {
            phase = 2;
            testCompassRevive(level, player);
        } else if (phase == 2 && ticks >= 150) {
            phase = 3;
            testUnsafeFallback(level, player);
        } else if (phase == 3 && ticks >= 170) {
            phase = 4;
            testReturnToLastPull(level, player);
        } else if (phase == 4 && ticks >= 190) {
            phase = 5;
            LOGGER.info("[arcatest] DONE");
        }
    }

    private static void setup(ServerLevel level, ServerPlayer player) {
        player.m_143403_(GameType.SURVIVAL);
        player.m_21153_(20.0F);
        startX = player.m_20185_();
        startY = player.m_20186_();
        startZ = player.m_20189_();
        Inventory inventory = player.m_150109_();
        for (int i = 0; i < inventory.m_6643_(); i++) {
            inventory.m_6836_(i, ItemStack.f_41583_);
        }
        ItemStack compass = new ItemStack(ModItems.ARCA_COMPASS.get(), 1);
        inventory.m_6836_(0, compass);
        inventory.f_35977_ = 0;

        int baseX = (int) Math.floor(startX);
        int baseY = (int) Math.floor(startY);
        int baseZ = (int) Math.floor(startZ);
        int[][] offsets = {{6, 0}, {-6, 0}, {0, 6}, {0, -6}, {9, 0}, {0, 9}, {-9, 0}, {0, -9}};
        for (int[] offset : offsets) {
            BlockPos anchor = new BlockPos(baseX + offset[0], baseY, baseZ + offset[1]);
            Vec3 safe = ArcaReviveHelper.findSafePosition(level, anchor);
            if (safe != null) {
                targetAnchor = anchor;
                break;
            }
        }
        if (targetAnchor == null) {
            LOGGER.info("[arcatest] FAIL: no safe target anchor around ({},{},{})", baseX, baseY, baseZ);
            phase = 5;
            return;
        }
        ArcaReviveHelper.setSelectedPos(compass, targetAnchor, level.m_46472_().m_135782_());
        LOGGER.info("[arcatest] setup: start=({},{},{}) targetAnchor={} hasSelected={}",
                String.format("%.2f", startX), String.format("%.2f", startY), String.format("%.2f", startZ),
                targetAnchor, ArcaReviveHelper.hasSelectedPos(compass));
    }

    private static void testCompassRevive(ServerLevel level, ServerPlayer player) {
        boolean result = SEHelper.teleportToArca(player);
        double dx = Math.abs(player.m_20185_() - (targetAnchor.m_123341_() + 0.5D));
        double dy = Math.abs(player.m_20186_() - targetAnchor.m_123342_());
        double dz = Math.abs(player.m_20189_() - (targetAnchor.m_123343_() + 0.5D));
        boolean pass = result && dx <= 3.0D && dy <= 3.0D && dz <= 3.0D;
        LOGGER.info("[arcatest] compass revive: result={} pos=({},{},{}) target={} near={} -> {}",
                result, String.format("%.2f", player.m_20185_()), String.format("%.2f", player.m_20186_()),
                String.format("%.2f", player.m_20189_()), targetAnchor, pass, pass ? "PASS" : "FAIL");
        afterPullX = player.m_20185_();
        afterPullY = player.m_20186_();
        afterPullZ = player.m_20189_();
    }

    private static void testUnsafeFallback(ServerLevel level, ServerPlayer player) {
        Inventory inventory = player.m_150109_();
        ItemStack compass = inventory.m_8020_(0);
        BlockPos skyAnchor = new BlockPos((int) Math.floor(player.m_20185_()),
                (int) Math.floor(player.m_20186_()) + 80, (int) Math.floor(player.m_20189_()));
        ArcaReviveHelper.setSelectedPos(compass, skyAnchor, level.m_46472_().m_135782_());
        double beforeX = player.m_20185_();
        double beforeY = player.m_20186_();
        double beforeZ = player.m_20189_();
        boolean result = SEHelper.teleportToArca(player);
        double moved = Math.abs(player.m_20185_() - beforeX) + Math.abs(player.m_20186_() - beforeY)
                + Math.abs(player.m_20189_() - beforeZ);
        boolean notAtSkyPoint = Math.abs(player.m_20186_() - skyAnchor.m_123342_()) > 5.0D;
        boolean pass = (result && notAtSkyPoint) || (!result && moved < 1.0E-3D);
        LOGGER.info("[arcatest] unsafe fallback: skyAnchor={} result={} moved={} notAtSkyPoint={} -> {}",
                skyAnchor, result, String.format("%.4f", moved), notAtSkyPoint, pass ? "PASS" : "FAIL");
        ArcaReviveHelper.clearSelectedPos(compass);
    }

    private static void testReturnToLastPull(ServerLevel level, ServerPlayer player) {
        Inventory inventory = player.m_150109_();
        ItemStack compass = inventory.m_8020_(0);
        LOGGER.info("[arcatest] return setup: selectedCleared={}", !ArcaReviveHelper.hasSelectedPos(compass));
        ResourceLocation dimension = level.m_46472_().m_135782_();
        ArcaReviveHelper.recordLastArcaPull(player,
                new ArcaReviveHelper.Source(dimension, afterPullX, afterPullY, afterPullZ));
        player.m_8999_(level, startX, startY, startZ, player.m_146908_(), player.m_146909_());
        boolean ok = ArcaReviveHelper.tryReturnToLastPull(player);
        double dx = Math.abs(player.m_20185_() - afterPullX);
        double dy = Math.abs(player.m_20186_() - afterPullY);
        double dz = Math.abs(player.m_20189_() - afterPullZ);
        boolean pass = ok && dx <= 2.0D && dy <= 2.0D && dz <= 2.0D;
        LOGGER.info("[arcatest] return to last pull: result={} recorded=({},{},{}) pos=({},{},{}) near={} -> {}",
                ok, String.format("%.2f", afterPullX), String.format("%.2f", afterPullY), String.format("%.2f", afterPullZ),
                String.format("%.2f", player.m_20185_()), String.format("%.2f", player.m_20186_()),
                String.format("%.2f", player.m_20189_()), pass, pass ? "PASS" : "FAIL");
    }
}
