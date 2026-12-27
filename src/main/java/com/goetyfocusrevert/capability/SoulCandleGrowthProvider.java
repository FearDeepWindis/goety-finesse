package com.goetyfocusrevert.capability;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;

/**
 * Capability provider attached to SoulCandlestickBlockEntity. Because it
 * implements INBTSerializable, Forge automatically stores its data in the
 * block entity's ForgeCaps tag.
 */
public final class SoulCandleGrowthProvider implements ICapabilityProvider, INBTSerializable<CompoundTag> {

    private final SoulCandleGrowthData data = new SoulCandleGrowthData();
    private final LazyOptional<ISoulCandleGrowth> holder = LazyOptional.of(() -> data);

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        if (cap == ModCapabilities.SOUL_CANDLE_GROWTH) {
            return holder.cast();
        }
        return LazyOptional.empty();
    }

    public void invalidate() {
        holder.invalidate();
    }

    @Override
    public CompoundTag serializeNBT() {
        return data.serializeNBT();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        data.deserializeNBT(nbt);
    }
}
