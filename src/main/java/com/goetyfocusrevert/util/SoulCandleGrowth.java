package com.goetyfocusrevert.util;

import com.Polarice3.Goety.api.blocks.entities.ISoulCandle;
import com.goetyfocusrevert.capability.ISoulCandleGrowth;
import com.goetyfocusrevert.capability.ModCapabilities;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ICapabilityProvider;

/**
 * Soul Candlestick supply growth:
 * - a candle gains one active-supply tick for every game tick it actually
 *   supplies soul energy to a Necro Brazier or Brew Cauldron;
 * - after every 5 seconds (100 ticks) of continuous supply, the supplied
 *   amount moves one step along ceil(1.5^stage): 1, 2, 3, 4, 6, 8, 12, 16
 *   (capped at 16);
 * - a gap of more than 5 seconds without supplying resets the growth;
 * - the supplied amount is clamped to the souls actually available in the
 *   cursed cage, so growth never creates free soul energy.
 */
public final class SoulCandleGrowth {

    public static final int INTERVAL_TICKS = 100;
    public static final int RESET_TICKS = 100;
    public static final int MAX_AMOUNT = 16;
    /** activeTicks at which the cap (stage 7) is reached. */
    private static final int MAX_ACTIVE_TICKS = 7 * INTERVAL_TICKS + 1;

    private SoulCandleGrowth() {
    }

    public static ISoulCandleGrowth getData(ISoulCandle candle) {
        if (candle == null) {
            return null;
        }
        try {
            if (candle instanceof ICapabilityProvider provider) {
                return provider.getCapability(ModCapabilities.SOUL_CANDLE_GROWTH, null)
                        .resolve().orElse(null);
            }
        } catch (Throwable ignored) {
            // Capability system unavailable (for example an unexpected stub object).
        }
        return null;
    }

    /**
     * Amount used by the mixin override of ISoulCandle#soulDrainAmount.
     */
    public static int currentAmount(ISoulCandle candle) {
        if (!GoetyFocusRevertConfig.SOUL_CANDLE_ENABLE_GROWTH.get()) {
            return 1;
        }
        ISoulCandleGrowth data = getData(candle);
        int amount = data == null ? 0 : data.getLastSuppliedAmount();
        return amount > 0 ? amount : 1;
    }

    /**
     * Handles one supply tick for a candle. Replaces the call to
     * ISoulCandle#drainSouls(BlockPos) in the consumer loops.
     */
    public static void supply(ISoulCandle candle, Level level, BlockPos pos) {
        if (!GoetyFocusRevertConfig.SOUL_CANDLE_ENABLE_GROWTH.get()) {
            candle.drainSouls(pos);
            return;
        }
        ISoulCandleGrowth data = getData(candle);
        if (data == null || level == null) {
            candle.drainSouls(pos);
            return;
        }

        long now = level.m_46467_();
        long last = data.getLastSupplyTick();
        int active = data.getActiveTicks();
        int stageBefore = stageFor(active);
        boolean tickAdvanced = last != now;

        if (tickAdvanced) {
            if (last == Long.MIN_VALUE || now < last || now - last > RESET_TICKS) {
                active = 0;
            }
            if (active < MAX_ACTIVE_TICKS) {
                ++active;
            }
            data.setActiveTicks(active);
            data.setLastSupplyTick(now);
        }

        int desired = amountFor(active);
        int available = Math.max(0, candle.getSouls());
        int actual = Math.min(desired, available);
        int oldAmount = data.getLastSuppliedAmount();

        data.setLastSuppliedAmount(actual);
        if (actual > 0) {
            // Lets the interface default drainSouls(BlockPos) use the same amount.
            candle.drainSouls(pos);
        }

        boolean stageChanged = stageFor(active) != stageBefore;
        boolean changed = oldAmount != actual || (tickAdvanced && (stageChanged || active == 1));
        if (changed && candle instanceof BlockEntity blockEntity) {
            blockEntity.m_6596_();
        }
    }

    private static int stageFor(int activeTicks) {
        return activeTicks <= 0 ? 0 : (activeTicks - 1) / INTERVAL_TICKS;
    }

    private static int amountFor(int activeTicks) {
        int stage = stageFor(activeTicks);
        int amount = (int) Math.ceil(Math.pow(1.5D, stage));
        return Math.max(1, Math.min(MAX_AMOUNT, amount));
    }
}
