package com.goetyfocusrevert.util;

import com.Polarice3.Goety.common.entities.neutral.ender.AbstractSnareling;
import com.Polarice3.Goety.init.ModTags;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Server-side state for a Snareling that binds a boss/untangleable creature
 * it cannot tangle. The boss is rooted the same way as Goety's Tangled effect
 * (without adding a MobEffect), is forced to target the binding Snareling,
 * and only the bound boss may damage that Snareling.
 */
public final class EnderlingBindingManager {

    private static final UUID TANGLED_SPEED_UUID = UUID.fromString("8246d3de-e765-487d-adda-18a1deb3e4a9");
    private static final UUID TANGLED_SWIM_UUID = UUID.fromString("862219f1-18f4-483a-94db-0d4c6c4fdef2");

    private static final AttributeModifier BIND_SPEED = new AttributeModifier(
            TANGLED_SPEED_UUID, "goety_finesse_bind_speed", -1.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    private static final AttributeModifier BIND_SWIM = new AttributeModifier(
            TANGLED_SWIM_UUID, "goety_finesse_bind_swim", -1.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);

    private static final Map<UUID, Binding> BY_BOSS = new HashMap<>();
    private static final Map<UUID, Binding> BY_BINDER = new HashMap<>();

    private EnderlingBindingManager() {
    }

    public static void tryBind(LivingEntity target, LivingEntity owner) {
        if (target == null || owner == null) {
            return;
        }
        if (target.m_9236_().f_46443_ || owner.m_9236_().f_46443_) {
            return;
        }
        if (!GoetyFocusRevertConfig.ENDERLING_SNARELING_BIND_BOSS.get()) {
            return;
        }
        if (!(target instanceof Mob boss) || !(owner instanceof AbstractSnareling binder)) {
            return;
        }
        if (boss == binder || boss.m_9236_() != binder.m_9236_()) {
            return;
        }
        if (!boss.m_6084_() || !binder.m_6084_() || boss.m_213877_() || binder.m_213877_()) {
            return;
        }
        if (!boss.m_6095_().m_204039_(ModTags.EntityTypes.UNTANGLEABLE)) {
            return;
        }
        if (BY_BOSS.containsKey(boss.m_20148_()) || BY_BINDER.containsKey(binder.m_20148_())) {
            return;
        }
        Binding binding = new Binding(boss, binder);
        BY_BOSS.put(boss.m_20148_(), binding);
        BY_BINDER.put(binder.m_20148_(), binding);

        addModifiers(boss);
        binder.setWebShooting(false);
        binder.setAnimationState(AbstractSnareling.IDLE);
        binder.postShootTick = 0;
        binder.m_6710_(boss);
        boss.m_6710_(binder);
        update(binding);
    }

    public static void tick() {
        if (BY_BOSS.isEmpty()) {
            return;
        }
        if (!GoetyFocusRevertConfig.ENDERLING_SNARELING_BIND_BOSS.get()) {
            releaseAll();
            return;
        }
        List<Binding> bindings = new ArrayList<>(BY_BOSS.values());
        for (Binding binding : bindings) {
            LivingEntity boss = binding.boss;
            AbstractSnareling binder = binding.binder;
            if (!boss.m_6084_() || !binder.m_6084_()
                    || boss.m_213877_() || binder.m_213877_()
                    || boss.m_9236_() != binder.m_9236_()) {
                release(binding);
            } else {
                update(binding);
            }
        }
    }

    public static boolean isBoundBoss(LivingEntity entity) {
        if (entity == null || entity.m_9236_().f_46443_) {
            return false;
        }
        Binding binding = BY_BOSS.get(entity.m_20148_());
        return binding != null && binding.boss == entity;
    }

    public static LivingEntity forcedTargetFor(LivingEntity entity) {
        if (entity == null || entity.m_9236_().f_46443_) {
            return null;
        }
        Binding binding = BY_BOSS.get(entity.m_20148_());
        if (binding != null && binding.boss == entity) {
            return binding.binder;
        }
        binding = BY_BINDER.get(entity.m_20148_());
        if (binding != null && binding.binder == entity) {
            return binding.boss;
        }
        return null;
    }

    public static boolean shouldCancelDamage(LivingEntity victim, Entity attacker) {
        if (victim == null) {
            return false;
        }
        Binding binding = BY_BINDER.get(victim.m_20148_());
        return binding != null && binding.binder == victim && attacker != binding.boss;
    }

    public static void onDeath(LivingEntity entity) {
        if (entity == null) {
            return;
        }
        Binding binding = BY_BOSS.get(entity.m_20148_());
        if (binding == null) {
            binding = BY_BINDER.get(entity.m_20148_());
        }
        if (binding != null) {
            release(binding);
        }
    }

    private static void releaseAll() {
        for (Binding binding : new ArrayList<>(BY_BOSS.values())) {
            release(binding);
        }
    }

    private static void release(Binding binding) {
        BY_BOSS.remove(binding.boss.m_20148_(), binding);
        BY_BINDER.remove(binding.binder.m_20148_(), binding);
        removeModifiers(binding.boss);
        if (binding.boss instanceof Mob bossMob && bossMob.m_5448_() == binding.binder) {
            bossMob.m_6710_(null);
        }
        if (binding.binder.m_5448_() == binding.boss) {
            binding.binder.m_6710_(null);
        }
        binding.binder.isFleeing = binding.oldFleeing;
        binding.binder.fleeCool = binding.oldFleeCool;
        binding.binder.fleeTime = binding.oldFleeTime;
        binding.binder.teleportCool = binding.oldTeleportCool;
        binding.binder.postShootTick = binding.oldPostShootTick;
        binding.binder.setWebShooting(binding.oldWebShooting);
    }

    private static void update(Binding binding) {
        LivingEntity boss = binding.boss;
        AbstractSnareling binder = binding.binder;

        if (boss instanceof Mob bossMob && bossMob.m_5448_() != binder) {
            bossMob.m_6710_(binder);
        }
        if (binder.m_5448_() != boss) {
            binder.m_6710_(boss);
        }

        // Keep the Snareling attached to the boss instead of fleeing or teleporting away.
        binder.isFleeing = false;
        binder.fleeTime = 0;
        binder.fleeCool = Math.max(binder.fleeCool, 20);
        binder.teleportCool = Math.max(binder.teleportCool, 20);
        if (binder.isWebShooting()) {
            binder.setWebShooting(false);
        }
        binder.m_21573_().m_26573_();

        double dx = binder.m_20185_() - boss.m_20185_();
        double dz = binder.m_20189_() - boss.m_20189_();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        if (horizontal < 1.0E-4D) {
            double angle = boss.m_217043_().m_188501_() * Math.PI * 2.0D;
            dx = Math.cos(angle);
            dz = Math.sin(angle);
        } else {
            dx /= horizontal;
            dz /= horizontal;
        }

        double offset = Math.min(1.5D, boss.m_20205_() * 0.5D + binder.m_20205_() * 0.5D + 0.05D);
        double targetX = boss.m_20185_() + dx * offset;
        double targetZ = boss.m_20189_() + dz * offset;
        double bossY = boss.m_20186_();
        double maxY = bossY + Math.max(0.0D, boss.m_20206_() - binder.m_20206_());
        double targetY = Math.max(bossY, Math.min(binder.m_20186_(), maxY));

        binder.m_6034_(targetX, targetY, targetZ);
        binder.m_20256_(Vec3.f_82478_);
    }

    private static void addModifiers(LivingEntity boss) {
        AttributeInstance speed = boss.m_21051_(Attributes.f_22279_);
        if (speed != null && speed.m_22111_(TANGLED_SPEED_UUID) == null) {
            speed.m_22118_(BIND_SPEED);
        }
        AttributeInstance swim = boss.m_21051_(ForgeMod.SWIM_SPEED.get());
        if (swim != null && swim.m_22111_(TANGLED_SWIM_UUID) == null) {
            swim.m_22118_(BIND_SWIM);
        }
    }

    private static void removeModifiers(LivingEntity boss) {
        AttributeInstance speed = boss.m_21051_(Attributes.f_22279_);
        if (speed != null) {
            speed.m_22127_(TANGLED_SPEED_UUID);
        }
        AttributeInstance swim = boss.m_21051_(ForgeMod.SWIM_SPEED.get());
        if (swim != null) {
            swim.m_22127_(TANGLED_SWIM_UUID);
        }
    }

    private static final class Binding {
        private final LivingEntity boss;
        private final AbstractSnareling binder;
        private final boolean oldFleeing;
        private final int oldFleeCool;
        private final int oldFleeTime;
        private final int oldTeleportCool;
        private final int oldPostShootTick;
        private final boolean oldWebShooting;

        private Binding(LivingEntity boss, AbstractSnareling binder) {
            this.boss = boss;
            this.binder = binder;
            this.oldFleeing = binder.isFleeing;
            this.oldFleeCool = binder.fleeCool;
            this.oldFleeTime = binder.fleeTime;
            this.oldTeleportCool = binder.teleportCool;
            this.oldPostShootTick = binder.postShootTick;
            this.oldWebShooting = binder.isWebShooting();
        }
    }
}
