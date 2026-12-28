package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.Polarice3.Goety.common.network.client.focus.CAddFocusToInventoryPacket;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.WandUtil;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import com.goetyfocusrevert.util.EdenStaffCompat;
import com.goetyfocusrevert.util.WandFinder;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Supplier;

/**
 * 魔杖界面里的「取出到背包」按钮：旧版把魔杖内部槽的聚晶放进背包的第一个空格。
 */
@Mixin(CAddFocusToInventoryPacket.class)
public abstract class CAddFocusToInventoryPacketMixin {

    @Inject(method = "consume", at = @At("HEAD"), cancellable = true)
    private static void goetyfocusrevert$legacyConsume(CAddFocusToInventoryPacket packet,
                                                      Supplier<NetworkEvent.Context> ctx,
                                                      CallbackInfo ci) {
        if (GoetyFocusRevertConfig.FOCUS_RESTORE_VANILLA.get()) {
            return;
        }
        ci.cancel();
        ctx.get().enqueueWork(() -> {
            Player player = ctx.get().getSender();
            if (player == null) {
                return;
            }
            EdenStaffCompat.prepareHands(player);

            ItemStack focus = WandUtil.findFocus(player);
            if (focus.m_41613_() <= 0) {
                return;
            }

            ItemStack wand = WandFinder.find(player, -1);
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

                for (int i = 0; i < player.m_150109_().f_35974_.size(); ++i) {
                    if (player.m_150109_().m_8020_(i).m_41619_()) {
                        player.m_150109_().m_6836_(i, wandFocus);
                        wandHandler.extractItem();
                        break;
                    }
                }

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
        });
        ctx.get().setPacketHandled(true);
    }
}
