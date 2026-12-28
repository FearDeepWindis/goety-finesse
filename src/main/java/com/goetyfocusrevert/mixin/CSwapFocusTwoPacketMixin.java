package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.Polarice3.Goety.common.network.client.focus.CSwapFocusTwoPacket;
import com.Polarice3.Goety.init.ModSounds;
import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import com.goetyfocusrevert.util.EdenStaffCompat;
import com.goetyfocusrevert.util.WandFinder;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 轮盘里点背包那一格：旧版是「背包这一格」和「魔杖内部槽」互换物品。
 *
 * 魔杖优先取手里的，手里没有就翻背包（见 WandFinder）。
 * 找不到魔杖直接返回，绝不把空栈丢给 SoulUsingItemHandler。
 */
@Mixin(CSwapFocusTwoPacket.class)
public abstract class CSwapFocusTwoPacketMixin {

    @Inject(method = "swapFocus", at = @At("HEAD"), cancellable = true)
    private static void goetyfocusrevert$legacySwap(int swapSlot, Player player, CallbackInfo ci) {
        if (GoetyFocusRevertConfig.FOCUS_RESTORE_VANILLA.get()) {
            return;
        }
        ci.cancel();
        if (player == null) {
            return;
        }
        EdenStaffCompat.prepareHands(player);

        ItemStack wand = WandFinder.find(player, swapSlot);
        if (wand.m_41619_()) {
            return;
        }
        if (!EdenStaffCompat.canEdit(player, wand)) {
            return;
        }
        EdenStaffCompat.prepare(player, wand);
        try {
            SoulUsingItemHandler wandHandler = SoulUsingItemHandler.get(wand);

            ItemStack wandFocus = wandHandler.getSlot();
            ItemStack invFocus = player.m_150109_().m_8020_(swapSlot);

            player.m_150109_().m_6836_(swapSlot, wandFocus);
            wandHandler.extractItem();
            wandHandler.insertItem(invFocus);

            GoetyFocusRevert.LOGGER.info("[goetyfocusrevert] swapFocus(slot {}) wand {} now holds {}",
                    swapSlot, WandFinder.describe(wand), WandFinder.describe(wandHandler.getSlot()));

            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.f_8906_.m_9829_(new ClientboundSoundPacket(
                        ModSounds.FOCUS_PICK.getHolder().get(),
                        SoundSource.PLAYERS,
                        serverPlayer.m_20182_().f_82479_,
                        serverPlayer.m_20182_().f_82480_,
                        serverPlayer.m_20182_().f_82481_,
                        1.0F, 1.0F, serverPlayer.m_9236_().m_213780_().m_188505_()));
            }
        } finally {
            EdenStaffCompat.endEdit(player, wand, true);
        }
    }
}
