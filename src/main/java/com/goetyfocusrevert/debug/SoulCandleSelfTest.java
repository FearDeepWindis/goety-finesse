package com.goetyfocusrevert.debug;

import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.blocks.entities.CursedCageBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.SoulCandlestickBlockEntity;
import com.Polarice3.Goety.common.items.ModItems;
import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.capability.ISoulCandleGrowth;
import com.goetyfocusrevert.capability.ModCapabilities;
import com.goetyfocusrevert.util.SoulCandleGrowth;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Soul candle growth self-test, enabled by -Dgoetyfocusrevert.candletest=1.
 * Places a Cursed Cage + Soul Candlestick, supplies souls for 701 ticks and
 * logs the grown amount at every stage boundary, then checks the 5s idle
 * reset and the "no free soul" clamp. It also checks the custom capability
 * and the item-handler capability on a Cursed Infuser.
 */
@Mod.EventBusSubscriber(modid = GoetyFocusRevert.MODID)
public final class SoulCandleSelfTest {

    private static final Logger LOG = LogManager.getLogger("goetyfocusrevert-candletest");

    private static int ticks;
    private static int phase;
    private static int supplied;
    private static int idle;
    private static long initialSouls;
    private static BlockPos cagePos;
    private static CursedCageBlockEntity cage;
    private static SoulCandlestickBlockEntity candle;

    private SoulCandleSelfTest() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (System.getProperty("goetyfocusrevert.candletest") == null) {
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
        if (ticks < 80) {
            return;
        }
        ServerPlayer player = players.get(0);
        ServerLevel level = (ServerLevel) player.m_9236_();

        if (phase == 0) {
            setUp(level, player);
            return;
        }
        if (phase == 1) {
            supplyTick(level);
            return;
        }
        if (phase == 2) {
            idle++;
            if (idle > 100) {
                SoulCandleGrowth.supply(candle, level, cagePos.m_7494_());
                ISoulCandleGrowth data = SoulCandleGrowth.getData(candle);
                LOG.info("[candletest] after 101 idle ticks: amount={} active={} expected=1",
                        candle.soulDrainAmount(), data == null ? -1 : data.getActiveTicks());
                phase = 3;
            }
            return;
        }
        if (phase == 3) {
            ItemStack totem = cage.getItem();
            CompoundTag tag = totem.m_41784_();
            tag.m_128405_("Souls", 1);
            cage.setItem(totem);
            SoulCandleGrowth.supply(candle, level, cagePos.m_7494_());
            LOG.info("[candletest] clamp check: cageSouls={} amount={}", cage.getSouls(), candle.soulDrainAmount());
            phase = 4;
            return;
        }
        if (phase == 4) {
            SoulCandleGrowth.supply(candle, level, cagePos.m_7494_());
            ISoulCandleGrowth data = SoulCandleGrowth.getData(candle);
            LOG.info("[candletest] empty check: cageSouls={} lastSuppliedAmount={}",
                    cage.getSouls(), data == null ? -1 : data.getLastSuppliedAmount());
            LOG.info("[candletest] DONE");
            phase = 5;
        }
    }

    private static void setUp(ServerLevel level, ServerPlayer player) {
        BlockPos base = player.m_20183_().m_7918_(3, 0, 3);
        cagePos = base;
        BlockPos candlePos = cagePos.m_7494_();
        level.m_7731_(cagePos, ModBlocks.CURSED_CAGE_BLOCK.get().m_49966_(), 3);
        level.m_7731_(candlePos, ModBlocks.SOUL_CANDLESTICK.get().m_49966_(), 3);
        BlockEntity cageBe = level.m_7702_(cagePos);
        BlockEntity candleBe = level.m_7702_(candlePos);
        if (!(cageBe instanceof CursedCageBlockEntity) || !(candleBe instanceof SoulCandlestickBlockEntity)) {
            LOG.info("[candletest] SETUP FAILED cage={} candle={}", cageBe, candleBe);
            phase = 5;
            return;
        }
        cage = (CursedCageBlockEntity) cageBe;
        candle = (SoulCandlestickBlockEntity) candleBe;
        ItemStack totem = new ItemStack(ModItems.TOTEM_OF_SOULS.get());
        CompoundTag totemTag = totem.m_41784_();
        totemTag.m_128405_("Souls", 100000);
        cage.setItem(totem);
        initialSouls = cage.getSouls();

        LazyOptional<ISoulCandleGrowth> growth = ((ICapabilityProvider) candle)
                .getCapability(ModCapabilities.SOUL_CANDLE_GROWTH, null);
        LOG.info("[candletest] setup: cageSouls={} checkCage={} growthCapability={}",
                cage.getSouls(), candle.checkCage(), growth.isPresent());

        BlockPos infuserPos = base.m_7918_(-6, 0, 0);
        level.m_7731_(infuserPos, ModBlocks.CURSED_INFUSER.get().m_49966_(), 3);
        BlockEntity infuser = level.m_7702_(infuserPos);
        if (infuser == null) {
            LOG.info("[candletest] infuser capability: no block entity placed");
        } else {
            LazyOptional<IItemHandler> handler = ((ICapabilityProvider) infuser)
                    .getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.DOWN);
            IItemHandler resolved = handler.resolve().orElse(null);
            LOG.info("[candletest] infuser capability: present={} slots={}",
                    handler.isPresent(), resolved == null ? -1 : resolved.getSlots());
        }
        phase = 1;
    }

    private static int expectedAmount(int count) {
        if (count <= 100) return 1;
        if (count <= 200) return 2;
        if (count <= 300) return 3;
        if (count <= 400) return 4;
        if (count <= 500) return 6;
        if (count <= 600) return 8;
        if (count <= 700) return 12;
        return 16;
    }

    private static void supplyTick(ServerLevel level) {
        supplied++;
        SoulCandleGrowth.supply(candle, level, cagePos.m_7494_());
        if (supplied == 1 || supplied == 100 || supplied == 101 || supplied == 201
                || supplied == 301 || supplied == 401 || supplied == 501
                || supplied == 601 || supplied == 701) {
            ISoulCandleGrowth data = SoulCandleGrowth.getData(candle);
            LOG.info("[candletest] supplied={} amount={} expected={} active={} drained={}",
                    supplied, candle.soulDrainAmount(), expectedAmount(supplied),
                    data == null ? -1 : data.getActiveTicks(), initialSouls - cage.getSouls());
        }
        if (supplied >= 701) {
            LOG.info("[candletest] growth phase done: drained={} (expected 3616)", initialSouls - cage.getSouls());
            phase = 2;
        }
    }
}
