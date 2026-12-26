package com.goetyfocusrevert.util;

import com.goetyfocusrevert.GoetyFocusRevert;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;

/**
 * Soft compatibility with AAACat's Eden Staff (伊甸喵杖).
 *
 * <p>AAACat does not keep the staff in the inventory: the real ItemStack lives in player
 * state and the inventory slot holds nothing. Everything that reads {@code getItemBySlot}
 * or {@code getSelectedItem} gets a cached <em>projection</em> ItemStack whose NBT is
 * periodically reset from the stored staff. Changing NBT on that projection without
 * calling AAACat's prepare/commit pair would be overwritten on the next tick - which is
 * exactly why focus swaps used to make the focus vanish.</p>
 *
 * <p>All AAACat classes are reached through reflection so this mod stays usable when
 * AAACat is not installed.</p>
 */
public final class EdenStaffCompat {

    private static final String HOLDING_CLASS = "com.acat.item.EdenStaffHolding";
    private static final boolean AVAILABLE;
    private static final Method IS_PROJECTION;
    private static final Method OPERATIONAL;
    private static final Method PREPARE;
    private static final Method COMMIT;
    private static final Method PREPARE_HANDS;
    private static final Method COMMIT_HANDS;
    private static final Method SYNC;
    private static boolean warned;

    static {
        boolean available = false;
        Method isProjection = null;
        Method operational = null;
        Method prepare = null;
        Method commit = null;
        Method prepareHands = null;
        Method commitHands = null;
        Method sync = null;
        try {
            if (ModList.get().isLoaded("aaacat")) {
                Class<?> holding = Class.forName(HOLDING_CLASS);
                isProjection = holding.getMethod("isProjection", ItemStack.class);
                operational = holding.getMethod("operational", LivingEntity.class, ItemStack.class);
                prepare = holding.getMethod("prepare", LivingEntity.class, ItemStack.class);
                commit = holding.getMethod("commit", LivingEntity.class, ItemStack.class);
                prepareHands = holding.getMethod("prepareHands", Player.class);
                commitHands = holding.getMethod("commitHands", Player.class);
                sync = holding.getMethod("sync", ServerPlayer.class);
                available = true;
            }
        } catch (Throwable t) {
            GoetyFocusRevert.LOGGER.warn("[goetyfocusrevert] AAACat Eden Staff compatibility unavailable: {}", t.toString());
        }
        AVAILABLE = available;
        IS_PROJECTION = isProjection;
        OPERATIONAL = operational;
        PREPARE = prepare;
        COMMIT = commit;
        PREPARE_HANDS = prepareHands;
        COMMIT_HANDS = commitHands;
        SYNC = sync;
    }

    private EdenStaffCompat() {
    }

    public static boolean isAvailable() {
        return AVAILABLE;
    }

    public static boolean isProjection(ItemStack stack) {
        if (!AVAILABLE || stack == null || stack.m_41619_()) {
            return false;
        }
        try {
            return (boolean) IS_PROJECTION.invoke(null, stack);
        } catch (Throwable t) {
            warnOnce(t);
            return false;
        }
    }

    private static void warnOnce(Throwable t) {
        if (!warned) {
            warned = true;
            GoetyFocusRevert.LOGGER.warn("[goetyfocusrevert] AAACat Eden Staff compatibility call failed: {}", t.toString());
        }
    }

    /** Refresh the cached main-hand / off-hand projections from the stored staff. */
    public static void prepareHands(Player player) {
        if (!AVAILABLE || player == null) {
            return;
        }
        try {
            PREPARE_HANDS.invoke(null, player);
        } catch (Throwable t) {
            warnOnce(t);
        }
    }

    /** Refresh one projection (no-op for normal ItemStacks). */
    public static void prepare(Player player, ItemStack wand) {
        if (!AVAILABLE || player == null || wand == null || wand.m_41619_()) {
            return;
        }
        try {
            if ((boolean) IS_PROJECTION.invoke(null, wand)) {
                PREPARE.invoke(null, player, wand);
            }
        } catch (Throwable t) {
            warnOnce(t);
        }
    }

    /**
     * Cancels the whole operation when the wand is an Eden Staff projection that is not
     * currently operational (staff withdrawn, state out of sync, ...). Normal wands always
     * return true.
     */
    public static boolean canEdit(Player player, ItemStack wand) {
        if (!AVAILABLE || player == null || wand == null || wand.m_41619_()) {
            return true;
        }
        try {
            if (!(boolean) IS_PROJECTION.invoke(null, wand)) {
                return true;
            }
            return (boolean) OPERATIONAL.invoke(null, player, wand);
        } catch (Throwable t) {
            warnOnce(t);
            return true;
        }
    }

    /** Commit the projection back into the stored staff and sync it to clients. */
    public static void endEdit(Player player, ItemStack wand, boolean sync) {
        if (!AVAILABLE || player == null || wand == null || wand.m_41619_()) {
            return;
        }
        try {
            if (!(boolean) IS_PROJECTION.invoke(null, wand)) {
                return;
            }
            COMMIT.invoke(null, player, wand);
            if (sync && player instanceof ServerPlayer serverPlayer) {
                SYNC.invoke(null, serverPlayer);
            }
        } catch (Throwable t) {
            warnOnce(t);
        }
    }

    /**
     * Wraps a write to a wand ItemStack: prepare, run, commit+sync.
     * Normal wands simply run the action.
     */
    public static boolean withWrite(Player player, ItemStack wand, Runnable action) {
        if (action == null) {
            return false;
        }
        if (!canEdit(player, wand)) {
            return false;
        }
        prepare(player, wand);
        try {
            action.run();
        } finally {
            endEdit(player, wand, true);
        }
        return true;
    }
}
