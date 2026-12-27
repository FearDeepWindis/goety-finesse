package com.goetyfocusrevert.grimoire;

import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GoetyFocusRevert.MODID)
public final class GrimoireEvents {

    private GrimoireEvents() {
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        GrimoireKind kind = GrimoireKind.fromStack(event.getItemStack());
        if (kind == null) {
            return;
        }
        // Only handle the server side: the client must still send its use-item packet.
        if (event.getSide() != LogicalSide.SERVER) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getEntity() instanceof ServerPlayer player) {
            ModNetwork.sendGrimoireData(player, GrimoireServer.buildSnapshot(player, kind, player.m_6144_()));
        }
    }
}
