package com.goetyfocusrevert.event;

import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import com.goetyfocusrevert.util.ArcaReviveHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

/**
 * 方舟指针交互：
 * - 右键方块：把被点击的方块本身设为指针的复活点（与指路石一致，潜行时也绑定）；
 * - 潜行右键空气：清除指针的复活点；
 * - 手持指针右键自己的灵魂方舟：传送回上次被灵魂方舟拉回前所在的位置。
 */
@Mod.EventBusSubscriber(modid = GoetyFocusRevert.MODID)
public final class ArcaEvents {

    private ArcaEvents() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        if (!ArcaReviveHelper.isCompass(stack) || !isActiveHand(player, event.getHand())) {
            return;
        }
        if (ArcaReviveHelper.isOwnArca(event.getLevel(), event.getPos(), player)
                && !GoetyFocusRevertConfig.ARCA_ENABLE_RETURN_TO_LAST_PULL.get()) {
            // Let Goety's original Arca interaction run when the return feature is disabled.
            return;
        }
        if (event.getSide() == LogicalSide.SERVER && player instanceof ServerPlayer serverPlayer) {
            Level level = event.getLevel();
            if (ArcaReviveHelper.isOwnArca(level, event.getPos(), player)) {
                ArcaReviveHelper.tryReturnToLastPull(serverPlayer);
            } else {
                BlockPos target = event.getPos();
                ResourceLocation dimension = level.m_46472_().m_135782_();
                ArcaReviveHelper.setSelectedPos(stack, target, dimension);
                serverPlayer.m_5661_(Component.m_237110_("message.goety_finesse.arca_point_set",
                        target.m_123341_(), target.m_123342_(), target.m_123343_(), dimension.m_135815_()), true);
                ArcaReviveHelper.playFeedback(player);
            }
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        if (!ArcaReviveHelper.isCompass(stack) || !isActiveHand(player, event.getHand())) {
            return;
        }
        if (!player.m_6144_() && !player.m_6047_()) {
            return;
        }
        if (event.getSide() == LogicalSide.SERVER && player instanceof ServerPlayer serverPlayer
                && ArcaReviveHelper.hasSelectedPos(stack)) {
            ArcaReviveHelper.clearSelectedPos(stack);
            serverPlayer.m_5661_(Component.m_237115_("message.goety_finesse.arca_point_cleared"), true);
            ArcaReviveHelper.playFeedback(player);
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    private static boolean isActiveHand(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND) {
            return true;
        }
        if (hand != InteractionHand.OFF_HAND) {
            return false;
        }
        return !ArcaReviveHelper.isCompass(player.m_21205_());
    }
}
