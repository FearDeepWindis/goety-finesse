package com.goetyfocusrevert.event;

import com.Polarice3.Goety.common.events.IllagerSpawner;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.curios.OminousCharmItem;
import com.Polarice3.Goety.common.listeners.IllagerAssaultListener;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.SEHelper;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import com.goetyfocusrevert.network.ModNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * Delays an illager hunt announced by Goety's {@link IllagerSpawner} so players wearing the
 * Alarming Charm get a countdown above the hotbar before the raiders actually arrive.
 *
 * The original Goety tick is cancelled before its spawning loop; when the countdown expires the
 * same spawning / bad omen / horn logic is executed against the current player position.
 */
public final class HuntWarningManager {

    private static final ThreadLocal<Capture> CAPTURE = new ThreadLocal<>();
    private static final List<PendingHunt> PENDING = new ArrayList<>();

    private HuntWarningManager() {
    }

    /**
     * Called instead of {@code SEHelper.getSoulAmountInt(player)} inside IllagerSpawner#tick.
     */
    public static int captureSoulLookup(Player player) {
        int raw = SEHelper.getSoulAmountInt(player);
        int limit = MobsConfig.IllagerAssaultSELimit.get();
        if (player instanceof ServerPlayer serverPlayer) {
            CAPTURE.set(new Capture(serverPlayer, Mth.m_14045_(raw, 0, limit)));
        } else {
            CAPTURE.remove();
        }
        return raw;
    }

    /**
     * Called right before Goety's spawn loop. Returns true when the original tick should be
     * cancelled because a delayed hunt is now scheduled (or already pending).
     */
    public static boolean trySchedule(IllagerSpawner spawner, ServerLevel level) {
        Capture capture = CAPTURE.get();
        CAPTURE.remove();
        if (capture == null) {
            return false;
        }
        if (!GoetyFocusRevertConfig.ALERTS_ENABLE_HUNT_WARNING.get()) {
            return false;
        }
        if (IllagerAssaultListener.ILLAGER_LIST.isEmpty()) {
            return false;
        }
        ServerPlayer player = capture.player;
        if (player.m_9236_() != level) {
            return false;
        }
        int lead = GoetyFocusRevertConfig.HUNT_WARNING_TICKS.get();
        if (lead <= 0) {
            return false;
        }
        if (!CuriosFinder.hasCurio(player, ModItems.ALARMING_CHARM.get())) {
            return false;
        }
        UUID playerId = player.m_20148_();
        for (PendingHunt pending : PENDING) {
            if (pending.level == level && pending.playerId.equals(playerId)) {
                return true;
            }
        }
        PENDING.add(new PendingHunt(spawner, level, player, capture.soulEnergy, level.m_46467_() + lead));
        ModNetwork.sendHuntWarning(player, lead);
        return true;
    }

    /**
     * Test helper used by /goetyfocusrevert hunt: schedules a real delayed hunt for the given
     * player without waiting for the random conditions in IllagerSpawner#tick. The countdown,
     * HUD packet and spawning loop all go through the normal PendingHunt path.
     */
    public static void scheduleTest(ServerPlayer player, int leadTicks) {
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        UUID playerId = player.m_20148_();
        PENDING.removeIf(pending -> pending.level == level && pending.playerId.equals(playerId));
        int limit = MobsConfig.IllagerAssaultSELimit.get();
        int threshold = MobsConfig.IllagerAssaultSEThreshold.get();
        int actual = Mth.m_14045_(SEHelper.getSoulAmountInt(player), 0, limit);
        long boosted = Math.max((long) threshold, Math.min((long) limit, (long) threshold * 5L));
        int energy = (int) Math.max((long) actual, boosted);
        int lead = Math.max(1, leadTicks);
        PENDING.add(new PendingHunt(new IllagerSpawner(), level, player, energy, level.m_46467_() + lead));
        ModNetwork.sendHuntWarning(player, lead);
    }

    /**
     * Called every server tick; fires due hunts.
     */
    public static void serverTick() {
        if (PENDING.isEmpty()) {
            return;
        }
        Iterator<PendingHunt> iterator = PENDING.iterator();
        while (iterator.hasNext()) {
            PendingHunt pending = iterator.next();
            if (pending.level.m_46467_() < pending.dueGameTime) {
                continue;
            }
            iterator.remove();
            ServerPlayer target = findPlayer(pending.level, pending.playerId);
            if (target == null) {
                continue;
            }
            if (target != pending.player || !target.m_6084_() || target.m_9236_() != pending.level
                    || target.m_5833_() || target.m_7500_()) {
                ModNetwork.sendHuntWarning(target, 0);
                continue;
            }
            executeHunt(pending, target);
            ModNetwork.sendHuntWarning(target, 0);
        }
    }

    public static void clear() {
        PENDING.clear();
        CAPTURE.remove();
    }

    private static ServerPlayer findPlayer(ServerLevel level, UUID playerId) {
        for (ServerPlayer player : level.m_7654_().m_6846_().m_11314_()) {
            if (player.m_20148_().equals(playerId)) {
                return player;
            }
        }
        return null;
    }

    private static void executeHunt(PendingHunt pending, ServerPlayer player) {
        ServerLevel level = pending.level;
        IllagerSpawner spawner = pending.spawner;
        RandomSource random = level.f_46441_;
        int soulEnergy = pending.soulEnergy;
        int k = (24 + random.m_188503_(24)) * (random.m_188499_() ? -1 : 1);
        int l = (24 + random.m_188503_(24)) * (random.m_188499_() ? -1 : 1);
        BlockPos.MutableBlockPos cursor = player.m_20183_().m_122032_().m_122184_(k, 0, l);
        if (!level.m_46749_(cursor)) {
            return;
        }
        int count = 0;
        label0:
        for (IllagerSpawner.IllagerDataType data : IllagerAssaultListener.ILLAGER_LIST.values()) {
            EntityType<?> entityType;
            if (data == null
                    || (entityType = (EntityType<?>) ForgeRegistries.ENTITY_TYPES.getValue(data.raider)) == null
                    || entityType == EntityType.f_20510_
                    || !((float)soulEnergy >= (float)MobsConfig.IllagerAssaultSEThreshold.get().intValue() * data.thresholdTimes)
                    || !(level.f_46441_.m_188501_() <= data.chance)) {
                continue;
            }
            ++count;
            int cost = (int)((float)soulEnergy / data.thresholdTimes);
            int total = Mth.m_14045_((int)(cost / MobsConfig.IllagerAssaultSEThreshold.get()), 1, data.maxExtraAmount) + 1;
            int randomTotal = level.f_46441_.m_188503_(total) + data.initExtraAmount;
            for (int k1 = 0; k1 < randomTotal; ++k1) {
                cursor.m_142448_(level.m_5452_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cursor).m_123342_());
                if (k1 == 0) {
                    if (!spawner.spawnRaider(data, entityType, level, cursor, random, soulEnergy, player)) {
                        continue label0;
                    }
                } else {
                    spawner.spawnRaider(data, entityType, level, cursor, random, soulEnergy, player);
                }
                cursor.m_142451_(cursor.m_123341_() + random.m_188503_(5) - random.m_188503_(5));
                cursor.m_142443_(cursor.m_123343_() + random.m_188503_(5) - random.m_188503_(5));
            }
        }
        if (soulEnergy >= MobsConfig.IllagerAssaultSELimit.get() && MobsConfig.SoulEnergyBadOmen.get()) {
            ItemStack itemStack = CuriosFinder.findCurioInAll(player, ModItems.OMINOUS_CHARM.get());
            if (itemStack.m_150930_(ModItems.OMINOUS_CHARM.get())) {
                OminousCharmItem.increaseOmenLevel(itemStack, 1);
            } else if (!player.m_21023_(MobEffects.f_19594_)) {
                player.m_7292_(new MobEffectInstance(MobEffects.f_19594_, 120000, 0, false, false));
            }
        }
        if (CuriosFinder.hasCurio(player, ModItems.ALARMING_CHARM.get())) {
            com.Polarice3.Goety.common.network.ModNetwork.sendToClient(player,
                    new SPlayPlayerSoundPacket(SoundEvents.f_12355_.m_203334_(), 64.0f, 1.0f));
        }
    }

    private static final class Capture {
        final ServerPlayer player;
        final int soulEnergy;

        Capture(ServerPlayer player, int soulEnergy) {
            this.player = player;
            this.soulEnergy = soulEnergy;
        }
    }

    private static final class PendingHunt {
        final IllagerSpawner spawner;
        final ServerLevel level;
        final UUID playerId;
        final ServerPlayer player;
        final int soulEnergy;
        final long dueGameTime;

        PendingHunt(IllagerSpawner spawner, ServerLevel level, ServerPlayer player, int soulEnergy, long dueGameTime) {
            this.spawner = spawner;
            this.level = level;
            this.playerId = player.m_20148_();
            this.player = player;
            this.soulEnergy = soulEnergy;
            this.dueGameTime = dueGameTime;
        }
    }
}
