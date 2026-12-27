package com.goetyfocusrevert.event;

import com.Polarice3.Goety.common.blocks.entities.BrewCauldronBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.CursedInfuserBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.GrimInfuserBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.SoulAbsorberBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.SoulCandlestickBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.SoulMenderBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.TrainingBlockEntity;
import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.capability.ContainerHandlerProvider;
import com.goetyfocusrevert.capability.SoulCandleGrowthProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Attaches per-block-entity capabilities:
 * - growth state for Soul Candlesticks (Soul Candle supply acceleration);
 * - a Forge ITEM_HANDLER view for Goety's hopper-accessible workstation
 *   containers, so container-aware hopper upgrades can find them.
 */
@Mod.EventBusSubscriber(modid = GoetyFocusRevert.MODID)
public final class CapabilityEvents {

    private static final ResourceLocation SOUL_CANDLE_GROWTH =
            new ResourceLocation(GoetyFocusRevert.MODID, "soul_candle_growth");
    private static final ResourceLocation CONTAINER_HANDLER =
            new ResourceLocation(GoetyFocusRevert.MODID, "container_handler");

    private CapabilityEvents() {
    }

    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<BlockEntity> event) {
        BlockEntity blockEntity = event.getObject();
        if (blockEntity instanceof SoulCandlestickBlockEntity) {
            SoulCandleGrowthProvider provider = new SoulCandleGrowthProvider();
            event.addCapability(SOUL_CANDLE_GROWTH, provider);
            event.addListener(provider::invalidate);
        }
        if (isHopperWorkstation(blockEntity)) {
            ContainerHandlerProvider provider = new ContainerHandlerProvider((WorldlyContainer) blockEntity);
            event.addCapability(CONTAINER_HANDLER, provider);
            event.addListener(provider::invalidate);
        }
    }

    /**
     * Goety workstations that implement WorldlyContainer (so vanilla hoppers
     * can already interact with them) and do not expose their own item handler.
     * BrewCauldron exposes zero accessible slots and has no item storage.
     */
    private static boolean isHopperWorkstation(BlockEntity blockEntity) {
        if (!(blockEntity instanceof WorldlyContainer)) {
            return false;
        }
        if (blockEntity instanceof BrewCauldronBlockEntity) {
            return false;
        }
        return blockEntity instanceof CursedInfuserBlockEntity
                || blockEntity instanceof GrimInfuserBlockEntity
                || blockEntity instanceof SoulAbsorberBlockEntity
                || blockEntity instanceof SoulMenderBlockEntity
                || blockEntity instanceof TrainingBlockEntity;
    }
}
