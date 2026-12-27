package com.goetyfocusrevert.capability;

import net.minecraft.nbt.CompoundTag;

/**
 * Default implementation of {@link ISoulCandleGrowth}.
 */
public final class SoulCandleGrowthData implements ISoulCandleGrowth {

    private static final String TAG_ACTIVE_TICKS = "ActiveTicks";
    private static final String TAG_LAST_SUPPLY_TICK = "LastSupplyTick";
    private static final String TAG_LAST_AMOUNT = "LastSuppliedAmount";

    private int activeTicks;
    private long lastSupplyTick = Long.MIN_VALUE;
    private int lastSuppliedAmount;

    @Override
    public int getActiveTicks() {
        return activeTicks;
    }

    @Override
    public void setActiveTicks(int ticks) {
        this.activeTicks = Math.max(0, ticks);
    }

    @Override
    public long getLastSupplyTick() {
        return lastSupplyTick;
    }

    @Override
    public void setLastSupplyTick(long tick) {
        this.lastSupplyTick = tick;
    }

    @Override
    public int getLastSuppliedAmount() {
        return lastSuppliedAmount;
    }

    @Override
    public void setLastSuppliedAmount(int amount) {
        this.lastSuppliedAmount = Math.max(0, amount);
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.m_128405_(TAG_ACTIVE_TICKS, activeTicks);
        tag.m_128356_(TAG_LAST_SUPPLY_TICK, lastSupplyTick);
        tag.m_128405_(TAG_LAST_AMOUNT, lastSuppliedAmount);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        if (tag == null) {
            return;
        }
        if (tag.m_128441_(TAG_ACTIVE_TICKS)) {
            setActiveTicks(tag.m_128451_(TAG_ACTIVE_TICKS));
        }
        if (tag.m_128441_(TAG_LAST_SUPPLY_TICK)) {
            setLastSupplyTick(tag.m_128454_(TAG_LAST_SUPPLY_TICK));
        }
        if (tag.m_128441_(TAG_LAST_AMOUNT)) {
            setLastSuppliedAmount(tag.m_128451_(TAG_LAST_AMOUNT));
        }
    }
}
