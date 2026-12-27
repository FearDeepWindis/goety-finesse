package com.goetyfocusrevert.capability;

import net.minecraft.core.Direction;
import net.minecraft.world.WorldlyContainer;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

/**
 * Exposes Goety's WorldlyContainer workstations to Forge item handler
 * consumers (for example Sophisticated Storage's hopper upgrade) without
 * changing their slot/direction rules.
 */
public final class ContainerHandlerProvider implements ICapabilityProvider {

    private final LazyOptional<IItemHandler> unsided;
    private final LazyOptional<IItemHandler>[] sided;

    @SuppressWarnings("unchecked")
    public ContainerHandlerProvider(WorldlyContainer container) {
        this.unsided = LazyOptional.of(() -> createHandler(container, null));
        this.sided = new LazyOptional[Direction.values().length];
        for (Direction direction : Direction.values()) {
            this.sided[direction.ordinal()] = LazyOptional.of(() -> createHandler(container, direction));
        }
    }

    private static IItemHandler createHandler(WorldlyContainer container, Direction side) {
        if (GoetyContainerHandler.supports(container)) {
            return new GoetyContainerHandler(container);
        }
        return new SidedInvWrapper(container, side);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        if (cap != ForgeCapabilities.ITEM_HANDLER) {
            return LazyOptional.empty();
        }
        if (side == null) {
            return unsided.cast();
        }
        return sided[side.ordinal()].cast();
    }

    public void invalidate() {
        unsided.invalidate();
        for (LazyOptional<IItemHandler> optional : sided) {
            optional.invalidate();
        }
    }
}
