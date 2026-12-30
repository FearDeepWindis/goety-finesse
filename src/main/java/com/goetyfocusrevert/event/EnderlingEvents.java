package com.goetyfocusrevert.event;

import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.util.EnderlingBindingManager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GoetyFocusRevert.MODID)
public final class EnderlingEvents {

    private EnderlingEvents() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        EnderlingBindingManager.tick();
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.m_9236_().f_46443_) {
            return;
        }
        if (EnderlingBindingManager.shouldCancelDamage(victim, event.getSource().m_7639_())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.m_9236_().f_46443_) {
            return;
        }
        LivingEntity forced = EnderlingBindingManager.forcedTargetFor(entity);
        if (forced != null && event.getNewTarget() != forced) {
            event.setNewTarget(forced);
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (!entity.m_9236_().f_46443_) {
            EnderlingBindingManager.onDeath(entity);
        }
    }
}
