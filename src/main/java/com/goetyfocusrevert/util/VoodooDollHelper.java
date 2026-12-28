package com.goetyfocusrevert.util;

import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.magic.TaglockKit;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import com.goetyfocusrevert.mixin.ServerPlayerInvulnerabilityAccessor;
import com.goetyfocusrevert.network.ModNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Collections;
import java.util.Optional;

/**
 * Server-side logic for the Goety Taglock Kit (the "voodoo doll"):
 * target HUD packets and the lethal-damage swap with a bound owned servant.
 */
public final class VoodooDollHelper {

    private static final int HUD_REFRESH_INTERVAL = 5;
    private static final Logger LOGGER = LogManager.getLogger("goetyfocusrevert");
    private static final boolean DEBUG = System.getProperty("goetyfocusrevert.voodootest") != null;

    private VoodooDollHelper() {
    }

    public static boolean isBoundDoll(ItemStack stack) {
        return stack.m_41720_() instanceof TaglockKit && TaglockKit.hasEntity(stack);
    }

    public static boolean isOnCooldown(Player player) {
        return player.m_36335_().m_41519_(ModItems.TAGLOCK_KIT.get());
    }

    /**
     * Called from the lethal-damage head injection, after the pendant had a chance
     * to revive the player. Returns true when the swap happened and death is cancelled.
     */
    public static boolean tryLethalSwap(ServerPlayer player) {
        // Called from checkTotemDeathProtection: the player's health is already <= 0 here,
        // so LivingEntity#isAlive() is false by design and must not be checked.
        if (player.m_7500_() || player.m_5833_()) {
            return false;
        }
        if (DEBUG) {
            ItemStack first = player.m_150109_().m_8020_(0);
            LivingEntity firstTarget = isBoundDoll(first) ? TaglockKit.getEntity(first) : null;
            LOGGER.info("[voodootest] tryLethalSwap entered: slot0Count={} bound={} target={}",
                    first.m_41613_(), isBoundDoll(first),
                    firstTarget == null ? "null" : firstTarget.m_5446_().getString());
        }
        if (isOnCooldown(player)) {
            if (DEBUG) {
                LOGGER.info("[voodootest] swap skipped: doll on cooldown");
            }
            return false;
        }
        Inventory inventory = player.m_150109_();
        for (int slot = 0; slot < inventory.m_6643_(); ++slot) {
            ItemStack doll = inventory.m_8020_(slot);
            if (doll.m_41619_() || !isBoundDoll(doll)) {
                continue;
            }
            LivingEntity target = TaglockKit.getEntity(doll);
            if (DEBUG) {
                LOGGER.info("[voodootest] swap candidate slot={} count={} target={} ownerOk={}",
                        slot, doll.m_41613_(), target == null ? "null" : target.m_5446_().getString(),
                        target instanceof IServant && ((IServant) target).getTrueOwner() == player);
            }
            final Inventory finalInventory = inventory;
            if (attemptSwap(player, doll, target, () -> {
                doll.m_41774_(1);
                finalInventory.m_6596_();
            })) {
                return true;
            }
        }
        return tryCurioSwap(player);
    }

    private static boolean tryCurioSwap(ServerPlayer player) {
        ICuriosItemHandler curios = CuriosApi.getCuriosInventory(player).resolve().orElse(null);
        if (curios == null) {
            return false;
        }
        Optional<SlotResult> found = curios.findFirstCurio(stack ->
                isBoundDoll(stack) && isOwnServantTarget(player, TaglockKit.getEntity(stack)));
        if (found.isEmpty()) {
            return false;
        }
        SlotResult result = found.get();
        SlotContext context = result.slotContext();
        ICurioStacksHandler stacksHandler = curios.getCurios().get(context.identifier());
        if (stacksHandler == null) {
            return false;
        }
        IDynamicStackHandler curioStacks = stacksHandler.getStacks();
        if (context.index() < 0 || context.index() >= curioStacks.getSlots()) {
            return false;
        }
        ItemStack doll = result.stack();
        LivingEntity target = TaglockKit.getEntity(doll);
        if (DEBUG) {
            LOGGER.info("[voodootest] curio swap candidate type={} index={} count={} target={}",
                    context.identifier(), context.index(), doll.m_41613_(),
                    target == null ? "null" : target.m_5446_().getString());
        }
        return attemptSwap(player, doll, target, () -> {
            doll.m_41774_(1);
            curioStacks.setStackInSlot(context.index(), doll.m_41619_() ? ItemStack.f_41583_ : doll);
            stacksHandler.update();
        });
    }

    private static boolean isOwnServantTarget(ServerPlayer player, LivingEntity target) {
        return target != null && target != player && target.m_6084_()
                && target instanceof IServant && ((IServant) target).getTrueOwner() == player;
    }

    private static boolean attemptSwap(ServerPlayer player, ItemStack doll, LivingEntity target, Runnable consume) {
        if (!isOwnServantTarget(player, target)) {
            return false;
        }
        if (!(target.m_9236_() instanceof ServerLevel targetLevel)
                || !(player.m_9236_() instanceof ServerLevel playerLevel)) {
            return false;
        }
        double px = player.m_20185_();
        double py = player.m_20186_();
        double pz = player.m_20189_();
        double tx = target.m_20185_();
        double ty = target.m_20186_();
        double tz = target.m_20189_();

        boolean servantMoved = target.m_264318_(playerLevel, px, py, pz, Collections.emptySet(),
                target.m_146908_(), target.m_146909_());
        if (DEBUG) {
            LOGGER.info("[voodootest] servantMoved={} targetLevel={} playerLevel={}",
                    servantMoved, targetLevel.m_46472_().m_135782_(), playerLevel.m_46472_().m_135782_());
        }
        if (!servantMoved) {
            return false;
        }
        player.m_264318_(targetLevel, tx, ty, tz, Collections.emptySet(),
                player.m_146908_(), player.m_146909_());
        float swapHeal = (float) GoetyFocusRevertConfig.VOODOO_SWAP_HEAL_AMOUNT.get().doubleValue();
        float restored = Math.max(Math.max(1.0F, swapHeal), player.m_21223_());
        player.m_21153_(Math.min(player.m_21233_(), restored));

        consume.run();

        int cooldown = GoetyFocusRevertConfig.VOODOO_COOLDOWN_TICKS.get();
        if (cooldown > 0) {
            player.m_36335_().m_41524_(ModItems.TAGLOCK_KIT.get(), cooldown);
        }
        int invulnerability = GoetyFocusRevertConfig.VOODOO_INVULNERABILITY_TICKS.get();
        if (invulnerability > 0) {
            ((ServerPlayerInvulnerabilityAccessor) player)
                    .goetyfocusrevert$setSpawnInvulnerableTime(invulnerability);
        }
        return true;
    }

    /**
     * Refreshes the HUD state for players holding a bound Taglock Kit.
     */
    public static void serverTick(ServerLevel level) {
        if (!GoetyFocusRevertConfig.VOODOO_SHOW_HUD.get()) {
            return;
        }
        if (level.m_46467_() % HUD_REFRESH_INTERVAL != 0L) {
            return;
        }
        for (ServerPlayer player : level.m_6907_()) {
            ItemStack held = heldBoundDoll(player);
            if (held == null) {
                continue;
            }
            LivingEntity target = TaglockKit.getEntity(held);
            String name = "";
            boolean hasPosition = false;
            double x = 0.0D;
            double y = 0.0D;
            double z = 0.0D;
            boolean sameDimension = false;
            String dimension = "";
            if (target != null && target != player && target.m_6084_()) {
                name = target.m_5446_().getString();
                x = target.m_20185_();
                y = target.m_20186_();
                z = target.m_20189_();
                hasPosition = true;
                sameDimension = target.m_9236_() == player.m_9236_();
                dimension = target.m_9236_().m_46472_().m_135782_().toString();
            } else if (TaglockKit.hasPlayerName(held)) {
                CompoundTag tag = held.m_41783_();
                if (tag != null) {
                    name = tag.m_128461_(TaglockKit.TAG_PLAYER_NAME);
                }
            }
            ModNetwork.sendVoodooTarget(player, name, hasPosition, x, y, z, sameDimension, dimension);
        }
    }

    private static ItemStack heldBoundDoll(ServerPlayer player) {
        ItemStack mainHand = player.m_21205_();
        if (isBoundDoll(mainHand)) {
            return mainHand;
        }
        ItemStack offHand = player.m_21206_();
        if (isBoundDoll(offHand)) {
            return offHand;
        }
        return null;
    }
}
