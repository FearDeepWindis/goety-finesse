package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.Polarice3.Goety.common.network.client.focus.CSwapFocusPacket;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.TotemFinder;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import com.goetyfocusrevert.util.EdenStaffCompat;
import com.goetyfocusrevert.util.WandBagStore;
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
 * 轮盘里点聚晶袋那一格：旧版是「袋里的这一格」和「魔杖内部槽」互换物品；
 * 2.5.61 起改成了「在袋里预约/取消预约」。这里把整个方法体换回旧版。
 */
@Mixin(CSwapFocusPacket.class)
public abstract class CSwapFocusPacketMixin {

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
        ItemStack wand = WandBagStore.findHeldWandWithBag(player);
        if (wand.m_41619_()) {
            wand = WandFinder.find(player, swapSlot);
        }
        if (wand.m_41619_()) {
            return;
        }
        if (!EdenStaffCompat.canEdit(player, wand)) {
            return;
        }
        EdenStaffCompat.prepare(player, wand);
        try {
            ItemStack bag = TotemFinder.findBag(player);
            if (bag.m_41613_() <= 0) {
                return;
            }
            FocusBagItemHandler bagHandler = FocusBagItemHandler.get(bag);
            SoulUsingItemHandler wandHandler = SoulUsingItemHandler.get(wand);

            ItemStack wandFocus = wandHandler.getSlot();
            ItemStack bagFocus = bagHandler.getStackInSlot(swapSlot);

            bagHandler.setStackInSlot(swapSlot, wandFocus);
            wandHandler.extractItem();
            wandHandler.insertItem(bagFocus);
            WandBagStore.saveBack(player, bag);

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
