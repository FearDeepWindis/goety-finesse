package com.goetyfocusrevert.util;

import com.Polarice3.Goety.common.blocks.entities.ArcaBlockEntity;
import com.Polarice3.Goety.common.items.ModItems;
import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Method;
import java.util.Optional;

/**
 * 方舟指针（Arca Compass）的“自选复活点”与“返回上次被方舟拉回位置”逻辑。
 *
 * 自选复活点保存在指针物品自身 NBT 中；上次被灵魂方舟拉回前的位置保存在玩家
 * 的 Forge 持久化数据里（Forge 运行时为 Entity 注入 getPersistentData）。
 * 返回值为 false 时由 Goety 原版 SEHelper.teleportToArca 继续执行（回到灵魂方舟/指路石）。
 */
public final class ArcaReviveHelper {

    private static final Logger LOGGER = LogManager.getLogger("goetyfocusrevert");
    private static final boolean DEBUG = System.getProperty("goetyfocusrevert.arcatest") != null;

    public static final String TAG_X = "GoetyFinesseReviveX";
    public static final String TAG_Y = "GoetyFinesseReviveY";
    public static final String TAG_Z = "GoetyFinesseReviveZ";
    public static final String TAG_DIM = "GoetyFinesseReviveDim";

    private static final String TAG_LAST_X = "GoetyFinesseLastArcaX";
    private static final String TAG_LAST_Y = "GoetyFinesseLastArcaY";
    private static final String TAG_LAST_Z = "GoetyFinesseLastArcaZ";
    private static final String TAG_LAST_DIM = "GoetyFinesseLastArcaDim";
    private static final String TAG_REVIVE_READY_AT = "GoetyFinesseArcaReviveReadyAt";
    private static final String TAG_RETURN_READY_AT = "GoetyFinesseArcaReturnReadyAt";

    private static final ThreadLocal<Source> PENDING_SOURCE = new ThreadLocal<>();
    private static Method persistentDataMethod;

    private ArcaReviveHelper() {
    }

    public record Source(ResourceLocation dimension, double x, double y, double z) {
    }

    public static boolean isCompass(ItemStack stack) {
        return stack != null && stack.m_41720_() == ModItems.ARCA_COMPASS.get();
    }

    // ---- selected revive point (stored on the compass item) ----

    public static boolean hasSelectedPos(ItemStack stack) {
        if (!isCompass(stack)) {
            return false;
        }
        CompoundTag tag = stack.m_41783_();
        return tag != null && tag.m_128441_(TAG_X) && tag.m_128441_(TAG_Y) && tag.m_128441_(TAG_Z) && tag.m_128441_(TAG_DIM);
    }

    public static BlockPos getSelectedPos(ItemStack stack) {
        CompoundTag tag = stack.m_41783_();
        if (tag == null || !tag.m_128441_(TAG_X) || !tag.m_128441_(TAG_Y) || !tag.m_128441_(TAG_Z)) {
            return null;
        }
        return new BlockPos(tag.m_128451_(TAG_X), tag.m_128451_(TAG_Y), tag.m_128451_(TAG_Z));
    }

    public static ResourceLocation getSelectedDimension(ItemStack stack) {
        CompoundTag tag = stack.m_41783_();
        if (tag == null || !tag.m_128441_(TAG_DIM)) {
            return null;
        }
        return ResourceLocation.m_135820_(tag.m_128461_(TAG_DIM));
    }

    public static void setSelectedPos(ItemStack stack, BlockPos pos, ResourceLocation dimension) {
        CompoundTag tag = stack.m_41784_();
        tag.m_128405_(TAG_X, pos.m_123341_());
        tag.m_128405_(TAG_Y, pos.m_123342_());
        tag.m_128405_(TAG_Z, pos.m_123343_());
        tag.m_128359_(TAG_DIM, dimension.m_135815_());
    }

    public static void clearSelectedPos(ItemStack stack) {
        CompoundTag tag = stack.m_41783_();
        if (tag != null) {
            tag.m_128473_(TAG_X);
            tag.m_128473_(TAG_Y);
            tag.m_128473_(TAG_Z);
            tag.m_128473_(TAG_DIM);
        }
    }

    public static ItemStack findCompassWithSelection(Player player) {
        ItemStack main = player.m_21205_();
        if (hasSelectedPos(main)) {
            return main;
        }
        ItemStack off = player.m_21206_();
        if (hasSelectedPos(off)) {
            return off;
        }
        Inventory inventory = player.m_150109_();
        for (int i = 0; i < inventory.m_6643_(); i++) {
            ItemStack stack = inventory.m_8020_(i);
            if (hasSelectedPos(stack)) {
                return stack;
            }
        }
        return ItemStack.f_41583_;
    }

    // ---- world / safe position helpers ----

    public static ServerLevel findLevel(MinecraftServer server, ResourceLocation dimension) {
        if (server == null || dimension == null) {
            return null;
        }
        for (ServerLevel level : server.m_129785_()) {
            if (level.m_46472_().m_135782_().equals(dimension)) {
                return level;
            }
        }
        return null;
    }

    public static Vec3 findSafePosition(ServerLevel level, BlockPos pos) {
        if (level == null || pos == null) {
            return null;
        }
        // 先同步加载目标区块，否则安全位置检查在未加载区块上无法得到可靠结果。
        level.m_7726_().m_7587_(pos.m_123341_() >> 4, pos.m_123343_() >> 4, ChunkStatus.f_62326_, true);
        Optional<Vec3> optional = RespawnAnchorBlock.m_55839_(EntityType.f_20532_, level, pos);
        if (optional.isEmpty()) {
            return null;
        }
        Vec3 vec3 = optional.get();
        if (!level.m_6857_().m_187562_(vec3.f_82479_, vec3.f_82480_, vec3.f_82481_)) {
            return null;
        }
        return vec3;
    }

    private static void teleport(ServerPlayer player, ServerLevel level, Vec3 target) {
        player.m_8127_();
        player.m_8999_(level, target.f_82479_, target.f_82480_, target.f_82481_, player.m_146908_(), player.m_146909_());
    }

    /**
     * 在 SEHelper.teleportToArca 入口调用：若背包里有设定了复活点的方舟指针，
     * 且该点存在安全落脚位置，则直接传送到那里并返回 true；否则返回 false，
     * 让 Goety 原版逻辑把玩家拉回灵魂方舟 / 指路石复活点。
     */
    public static boolean tryCompassRevive(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return false;
        }
        if (!GoetyFocusRevertConfig.ARCA_ENABLE_COMPASS_REVIVE.get()) {
            return false;
        }
        ItemStack compass = findCompassWithSelection(serverPlayer);
        if (compass.m_41619_()) {
            return false;
        }
        long now = serverPlayer.m_9236_().m_46467_();
        long readyAt = persistentLong(serverPlayer, TAG_REVIVE_READY_AT);
        if (readyAt > now) {
            long seconds = (readyAt - now + 19L) / 20L;
            serverPlayer.m_5661_(Component.m_237110_("message.goety_finesse.arca_point_cooldown", seconds), true);
            return false;
        }
        BlockPos pos = getSelectedPos(compass);
        ResourceLocation dimension = getSelectedDimension(compass);
        ServerLevel level = findLevel(serverPlayer.m_20194_(), dimension);
        Vec3 safe = findSafePosition(level, pos);
        if (safe == null) {
            serverPlayer.m_5661_(Component.m_237115_("message.goety_finesse.arca_point_failed"), true);
            if (DEBUG) {
                LOGGER.info("[arcatest] compass revive point {} dim={} has no safe spot; fallback to Arca", pos, dimension);
            }
            return false;
        }
        teleport(serverPlayer, level, safe);
        int cooldownTicks = GoetyFocusRevertConfig.ARCA_COMPASS_REVIVE_COOLDOWN_TICKS.get();
        if (cooldownTicks > 0) {
            setPersistentLong(serverPlayer, TAG_REVIVE_READY_AT, now + cooldownTicks);
        }
        serverPlayer.m_5661_(Component.m_237115_("message.goety_finesse.arca_point_revived"), true);
        if (DEBUG) {
            LOGGER.info("[arcatest] compass revive at {} dim={} safePos=({},{},{})", pos, dimension,
                    String.format("%.2f", safe.f_82479_), String.format("%.2f", safe.f_82480_), String.format("%.2f", safe.f_82481_));
        }
        return true;
    }

    // ---- last position pulled from by the soul arca ----

    private static CompoundTag persistentData(Player player) {
        try {
            if (persistentDataMethod == null) {
                persistentDataMethod = Entity.class.getMethod("getPersistentData");
            }
            Object result = persistentDataMethod.invoke(player);
            if (result instanceof CompoundTag tag) {
                return tag;
            }
        } catch (Throwable t) {
            LOGGER.warn("[{}] cannot access Forge persistent data: {}", GoetyFocusRevert.MODID, t.toString());
        }
        return null;
    }

    private static long persistentLong(Player player, String key) {
        CompoundTag data = persistentData(player);
        return data == null ? 0L : data.m_128454_(key);
    }

    private static void setPersistentLong(Player player, String key, long value) {
        CompoundTag data = persistentData(player);
        if (data != null) {
            data.m_128356_(key, value);
        }
    }

    public static void savePendingSource(Player player) {
        PENDING_SOURCE.set(new Source(
                player.m_9236_().m_46472_().m_135782_(),
                player.m_20185_(), player.m_20186_(), player.m_20189_()));
    }

    public static Source takePendingSource() {
        Source source = PENDING_SOURCE.get();
        PENDING_SOURCE.remove();
        return source;
    }

    public static void clearPendingSource() {
        PENDING_SOURCE.remove();
    }

    public static void recordLastArcaPull(Player player, Source source) {
        if (source == null) {
            return;
        }
        CompoundTag data = persistentData(player);
        if (data == null) {
            return;
        }
        data.m_128347_(TAG_LAST_X, source.x());
        data.m_128347_(TAG_LAST_Y, source.y());
        data.m_128347_(TAG_LAST_Z, source.z());
        data.m_128359_(TAG_LAST_DIM, source.dimension().m_135815_());
        if (DEBUG) {
            LOGGER.info("[arcatest] recorded last Arca pull source=({},{},{}) dim={}",
                    String.format("%.2f", source.x()), String.format("%.2f", source.y()), String.format("%.2f", source.z()), source.dimension());
        }
    }

    public static boolean tryReturnToLastPull(ServerPlayer player) {
        if (!GoetyFocusRevertConfig.ARCA_ENABLE_RETURN_TO_LAST_PULL.get()) {
            return false;
        }
        long now = player.m_9236_().m_46467_();
        long readyAt = persistentLong(player, TAG_RETURN_READY_AT);
        if (readyAt > now) {
            long seconds = (readyAt - now + 19L) / 20L;
            player.m_5661_(Component.m_237110_("message.goety_finesse.arca_return_cooldown", seconds), true);
            return false;
        }
        CompoundTag data = persistentData(player);
        if (data == null || !data.m_128441_(TAG_LAST_X) || !data.m_128441_(TAG_LAST_Y)
                || !data.m_128441_(TAG_LAST_Z) || !data.m_128441_(TAG_LAST_DIM)) {
            player.m_5661_(Component.m_237115_("message.goety_finesse.arca_no_pull"), true);
            if (DEBUG) {
                LOGGER.info("[arcatest] no last Arca pull recorded");
            }
            return false;
        }
        ResourceLocation dimension = ResourceLocation.m_135820_(data.m_128461_(TAG_LAST_DIM));
        ServerLevel level = findLevel(player.m_20194_(), dimension);
        BlockPos anchor = BlockPos.m_274561_(data.m_128459_(TAG_LAST_X), data.m_128459_(TAG_LAST_Y), data.m_128459_(TAG_LAST_Z));
        Vec3 safe = findSafePosition(level, anchor);
        if (safe == null) {
            player.m_5661_(Component.m_237115_("message.goety_finesse.arca_return_unavailable"), true);
            if (DEBUG) {
                LOGGER.info("[arcatest] last Arca pull position {} dim={} unavailable", anchor, dimension);
            }
            return false;
        }
        teleport(player, level, safe);
        int cooldownTicks = GoetyFocusRevertConfig.ARCA_RETURN_COOLDOWN_TICKS.get();
        if (cooldownTicks > 0) {
            setPersistentLong(player, TAG_RETURN_READY_AT, now + cooldownTicks);
        }
        player.m_5661_(Component.m_237115_("message.goety_finesse.arca_returned"), true);
        if (DEBUG) {
            LOGGER.info("[arcatest] returned to last Arca pull position {} dim={} safePos=({},{},{})", anchor, dimension,
                    String.format("%.2f", safe.f_82479_), String.format("%.2f", safe.f_82480_), String.format("%.2f", safe.f_82481_));
        }
        return true;
    }

    public static boolean isOwnArca(Level level, BlockPos pos, Player player) {
        if (level == null || pos == null) {
            return false;
        }
        return level.m_7702_(pos) instanceof ArcaBlockEntity arca && arca.getPlayer() == player;
    }

    public static void playFeedback(Player player) {
        player.m_5496_(SoundEvents.f_12326_, 1.0f, 1.0f);
    }
}
