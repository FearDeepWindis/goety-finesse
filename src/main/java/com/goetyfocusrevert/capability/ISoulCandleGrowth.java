package com.goetyfocusrevert.capability;

import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.util.INBTSerializable;

/**
 * Per-soul-candlestick growth state. Stored on the block entity through
 * Forge's ForgeCaps NBT, so it persists across chunk unloads and reloads.
 */
public interface ISoulCandleGrowth extends INBTSerializable<CompoundTag> {

    int getActiveTicks();

    void setActiveTicks(int ticks);

    long getLastSupplyTick();

    void setLastSupplyTick(long tick);

    int getLastSuppliedAmount();

    void setLastSuppliedAmount(int amount);
}
