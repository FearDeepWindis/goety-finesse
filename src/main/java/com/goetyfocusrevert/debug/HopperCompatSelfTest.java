package com.goetyfocusrevert.debug;

import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.blocks.entities.CursedInfuserBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.GrimInfuserBlockEntity;
import com.Polarice3.Goety.common.items.ModItems;
import com.goetyfocusrevert.GoetyFocusRevert;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Reproduces the Sophisticated Storage hopper-upgrade transfer (simulate insert,
 * then extract and insert the movable amount) against Goety's infusers.
 * Enabled by -Dgoetyfocusrevert.hoppertest=1.
 */
@Mod.EventBusSubscriber(modid = GoetyFocusRevert.MODID)
public final class HopperCompatSelfTest {

    private static final Logger LOG = LogManager.getLogger("goetyfocusrevert-hoppertest");
    private static final int MAX_TRANSFER = 4;

    private static int ticks;
    private static int phase;
    private static int wait;
    private static ServerLevel level;
    private static BlockPos cursedPos;
    private static BlockPos grimPos;
    private static IItemHandler cursedHandler;
    private static IItemHandler grimHandler;
    private static ItemStackHandler cursedSource;
    private static ItemStackHandler grimSource;
    private static Item cursedIngot;
    private static Item ironIngot;
    private static int movedToGrim;
    private static int cursedDrops;
    private static int grimAttempts;
    private static int grimTicks;

    private HopperCompatSelfTest() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (System.getProperty("goetyfocusrevert.hoppertest") == null) {
            return;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        List<ServerPlayer> players = server.m_6846_().m_11314_();
        if (players.isEmpty()) {
            return;
        }
        ticks++;
        if (ticks < 80) {
            return;
        }
        ServerPlayer player = players.get(0);
        if (level == null) {
            level = (ServerLevel) player.m_9236_();
            setUp(player);
            return;
        }
        if (level != (ServerLevel) player.m_9236_()) {
            return;
        }
        if (phase == 1) {
            phase1Cursed();
            return;
        }
        if (phase == 2) {
            phase2Grim();
            return;
        }
        if (phase == 3) {
            phase3Finish();
        }
    }

    private static void setUp(ServerPlayer player) {
        BlockPos base = player.m_20183_();
        cursedPos = base.m_7918_(-12, 0, 12);
        grimPos = base.m_7918_(12, 0, 12);
        if (!prepareInfuser(cursedPos, ModBlocks.CURSED_INFUSER.get())) {
            LOG.info("[hoppertest] SETUP FAILED cursed infuser");
            phase = 4;
            return;
        }
        if (!prepareInfuser(grimPos, ModBlocks.GRIM_INFUSER.get())) {
            LOG.info("[hoppertest] SETUP FAILED grim infuser");
            phase = 4;
            return;
        }
        BlockEntity cursedBe = level.m_7702_(cursedPos);
        BlockEntity grimBe = level.m_7702_(grimPos);
        cursedHandler = ((ICapabilityProvider) cursedBe)
                .getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.DOWN)
                .resolve().orElse(null);
        grimHandler = ((ICapabilityProvider) grimBe)
                .getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.DOWN)
                .resolve().orElse(null);
        ironIngot = ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft", "iron_ingot"));
        cursedIngot = ModItems.CURSED_METAL_INGOT.get();
        if (ironIngot == null || cursedIngot == null) {
            LOG.info("[hoppertest] SETUP FAILED items iron={} cursed={}", ironIngot, cursedIngot);
            phase = 4;
            return;
        }
        cursedSource = new ItemStackHandler(1);
        cursedSource.setStackInSlot(0, new ItemStack(ironIngot, 8));
        grimSource = new ItemStackHandler(1);
        grimSource.setStackInSlot(0, new ItemStack(ironIngot, 448));
        LOG.info("[hoppertest] setup: cursed present={} slots={} grim present={} slots={}",
                cursedHandler != null, cursedHandler == null ? -1 : cursedHandler.getSlots(),
                grimHandler != null, grimHandler == null ? -1 : grimHandler.getSlots());
        LOG.info("[hoppertest] handler classes: cursed={} grim={}",
                cursedHandler == null ? "null" : cursedHandler.getClass().getName(),
                grimHandler == null ? "null" : grimHandler.getClass().getName());
        phase = 1;
        wait = 0;
    }

    private static boolean prepareInfuser(BlockPos pos, Block infuserBlock) {
        level.m_7731_(pos.m_7495_(), Blocks.f_50085_.m_49966_(), 3);
        Block floor = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("minecraft", "stone"));
        if (floor != null) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    level.m_7731_(pos.m_7918_(dx, 0, dz), floor.m_49966_(), 3);
                }
            }
        }
        Block air = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("minecraft", "air"));
        if (air != null) {
            for (int dy = 1; dy <= 3; dy++) {
                level.m_7731_(pos.m_7495_().m_7918_(0, dy, 0), air.m_49966_(), 2);
            }
        }
        level.m_7731_(pos, infuserBlock.m_49966_(), 3);
        return level.m_7702_(pos) instanceof CursedInfuserBlockEntity
                || level.m_7702_(pos) instanceof GrimInfuserBlockEntity;
    }

    private static void phase1Cursed() {
        if (wait == 0) {
            boolean simulateClean = simulateLeavesContainerEmpty();
            LOG.info("[hoppertest] simulate on clean container: clean={} slot={}",
                    simulateClean, cursedHandler.getStackInSlot(0).m_41613_());
            boolean moved = hopperMove(cursedSource, cursedHandler, MAX_TRANSFER);
            LOG.info("[hoppertest] cursed move: moved={} source={} slot={}",
                    moved, cursedSource.getStackInSlot(0).m_41613_(),
                    cursedHandler.getStackInSlot(0).m_41613_());
            wait = 1;
            return;
        }
        wait++;
        if (wait >= 80) {
            cursedDrops = countDrops(cursedPos, cursedIngot);
            LOG.info("[hoppertest] cursed output: drops={} source={} slot={} (expected drops=1, source=7, slot=0)",
                    cursedDrops, cursedSource.getStackInSlot(0).m_41613_(),
                    cursedHandler.getStackInSlot(0).m_41613_());
            phase = 2;
            wait = 0;
        }
    }

    private static boolean simulateLeavesContainerEmpty() {
        // Re-run the simulation portion of a hopper transfer: it must not
        // change the server-side container contents.
        ItemStack probe = new ItemStack(ironIngot, MAX_TRANSFER);
        insertAll(cursedHandler, probe, true);
        return level.m_7702_(cursedPos) instanceof CursedInfuserBlockEntity infuser
                && infuser.m_8020_(0).m_41619_();
    }

    private static void phase2Grim() {
        grimTicks++;
        if (grimSource.getStackInSlot(0).m_41619_()) {
            int drops = countDrops(grimPos, cursedIngot);
            if (drops >= 448) {
                phase3Finish();
                return;
            }
            if (grimTicks > 800) {
                int inSlots = 0;
                for (int i = 0; i < grimHandler.getSlots(); i++) {
                    inSlots += grimHandler.getStackInSlot(i).m_41613_();
                }
                LOG.info("[hoppertest] grim TIMEOUT: drops={} source={} inSlots={} attempts={}",
                        drops, grimSource.getStackInSlot(0).m_41613_(), inSlots, grimAttempts);
                phase = 4;
            }
            return;
        }
        {
            boolean moved = hopperMove(grimSource, grimHandler, MAX_TRANSFER);
            grimAttempts++;
            if (moved) {
                movedToGrim += MAX_TRANSFER;
            }
            if (grimAttempts % 20 == 0) {
                LOG.info("[hoppertest] grim progress: attempts={} moved={} source={} drops={}",
                        grimAttempts, movedToGrim,
                        grimSource.getStackInSlot(0).m_41613_(),
                        countDrops(grimPos, cursedIngot));
            }
        }
    }

    private static void phase3Finish() {
        wait++;
        if (wait < 2) {
            return;
        }
        wait = 0;
        int drops = countDrops(grimPos, cursedIngot);
        boolean empty = true;
        for (int i = 0; i < grimHandler.getSlots(); i++) {
            if (!grimHandler.getStackInSlot(i).m_41619_()) {
                empty = false;
                break;
            }
        }
        if (empty && drops >= 448) {
            LOG.info("[hoppertest] grim result: drops={} source={} empty={} expectedDrops=448",
                    drops, grimSource.getStackInSlot(0).m_41613_(), empty);
            boolean ok = drops == 448 && grimSource.getStackInSlot(0).m_41619_();
            LOG.info("[hoppertest] {}", ok ? "PASS" : "FAIL");
            LOG.info("[hoppertest] DONE");
            phase = 4;
        }
    }

    private static int countDrops(BlockPos pos, Item item) {
        AABB box = new AABB(pos).m_82400_(16.0D);
        int count = 0;
        for (ItemEntity entity : level.m_6443_(ItemEntity.class, box, e -> e.m_32055_().m_41720_() == item)) {
            count += entity.m_32055_().m_41613_();
        }
        return count;
    }

    private static ItemStack insertAll(IItemHandler handler, ItemStack stack, boolean simulate) {
        ItemStack remaining = stack.m_41777_();
        if (handler.getSlots() <= 1) {
            LOG.info("[hoppertest] insertAll: slots={} in={} simulate={}",
                    handler.getSlots(), remaining.m_41613_(), simulate);
        }
        for (int slot = 0; slot < handler.getSlots() && !remaining.m_41619_(); slot++) {
            remaining = handler.insertItem(slot, remaining, simulate);
        }
        return remaining;
    }

    /**
     * Mirrors Sophisticated Storage HopperUpgradeWrapper.moveItems.
     */
    private static boolean hopperMove(IItemHandler source, IItemHandler target, int maxTransfer) {
        for (int slot = 0; slot < source.getSlots(); slot++) {
            ItemStack slotStack = source.getStackInSlot(slot);
            if (slotStack.m_41619_()) {
                continue;
            }
            ItemStack extracted = source.extractItem(slot, maxTransfer, true);
            if (extracted.m_41619_()) {
                continue;
            }
            ItemStack remainder = insertAll(target, extracted.m_41777_(), true);
            if (target.getSlots() <= 1) {
                LOG.info("[hoppertest] hopperMove: sourceSlot={} extracted={} remainder={} targetClass={}",
                        slotStack.m_41613_(), extracted.m_41613_(), remainder.m_41613_(),
                        target.getClass().getSimpleName());
            }
            if (remainder.m_41613_() >= extracted.m_41613_()) {
                continue;
            }
            int moving = extracted.m_41613_() - remainder.m_41613_();
            ItemStack actual = source.extractItem(slot, moving, false);
            insertAll(target, actual, false);
            if (target.getSlots() <= 1) {
                LOG.info("[hoppertest] hopperMove actual: actualExtracted={} sourceAfter={} targetSlot0={}",
                        actual.m_41613_(), source.getStackInSlot(slot).m_41613_(),
                        target.getStackInSlot(0).m_41613_());
            }
            return true;
        }
        return false;
    }
}
