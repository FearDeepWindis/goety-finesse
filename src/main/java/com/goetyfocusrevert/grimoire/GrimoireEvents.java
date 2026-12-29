package com.goetyfocusrevert.grimoire;

import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import com.goetyfocusrevert.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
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
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        Player player = (Player) event.getEntity();
        if (!GoetyFocusRevertConfig.GRIMOIRE_ENABLE_SCREEN.get()) {
            return;
        }
        // Right-clicking a living entity goes through the book's original entity
        // interaction (add/remove). Do not open the management screen in that case.
        if (isLookingAtLivingEntity(player)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.PASS);
            return;
        }
        // Only handle the server side: the client must still send its use-item packet.
        if (event.getSide() != LogicalSide.SERVER) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (player instanceof ServerPlayer) {
            ModNetwork.sendGrimoireData((ServerPlayer) player, GrimoireServer.buildSnapshot((ServerPlayer) player, kind, ((ServerPlayer) player).m_6144_()));
        }
    }

    private static boolean isLookingAtLivingEntity(Player player) {
        Vec3 eye = player.m_20299_(1.0F);
        Vec3 look = player.m_20252_(1.0F);
        double reach = 4.5D;
        Vec3 end = eye.m_82549_(look.m_82490_(reach));
        AABB box = player.m_20191_().m_82383_(look.m_82490_(reach)).m_82400_(1.0D);
        EntityHitResult hit = ProjectileUtil.m_37287_(player, eye, end, box,
                new java.util.function.Predicate<Entity>() {
                    @Override
                    public boolean test(Entity entity) {
                        return entity instanceof LivingEntity && entity.m_6084_() && !entity.m_5833_();
                    }
                }, reach);
        return hit != null && hit.m_82443_() != null;
    }
}
