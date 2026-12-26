package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.client.inventory.container.FocusBagContainer;
import com.Polarice3.Goety.client.inventory.container.FocusPackContainer;
import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import com.Polarice3.Goety.common.items.magic.FocusPack;
import com.Polarice3.Goety.common.network.client.CBagKeyPacket;
import com.Polarice3.Goety.utils.TotemFinder;
import com.goetyfocusrevert.util.EdenStaffCompat;
import com.goetyfocusrevert.util.WandBagStore;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Supplier;

/**
 * C key opens the focus bag like Goety does, but when the bag is stored inside a wand
 * it opens a handler that writes every change back into the wand's NBT.
 */
@Mixin(CBagKeyPacket.class)
public abstract class CBagKeyPacketMixin {

    @Inject(method = "consume", at = @At("HEAD"), cancellable = true)
    private static void goetyfocusrevert$openWandBag(CBagKeyPacket packet,
                                                    Supplier<NetworkEvent.Context> ctx,
                                                    CallbackInfo ci) {
        ci.cancel();
        ctx.get().enqueueWork(() -> {
            Player sender = ctx.get().getSender();
            if (!(sender instanceof ServerPlayer player)) {
                return;
            }
            EdenStaffCompat.prepareHands(player);
            ItemStack wand = WandBagStore.findHeldWandWithBag(player);
            if (!wand.m_41619_()) {
                if (!EdenStaffCompat.canEdit(player, wand)) {
                    return;
                }
                EdenStaffCompat.prepare(player, wand);
                if (WandBagStore.openBag(player, wand)) {
                    return;
                }
            }
            ItemStack bag = TotemFinder.findBag(player);
            if (bag.m_41619_()) {
                return;
            }
            SimpleMenuProvider provider = new SimpleMenuProvider((id, inventory, p) ->
                    new FocusBagContainer(id, inventory, FocusBagItemHandler.get(bag), bag),
                    Component.m_237115_(bag.m_41778_()));
            if (bag.m_41720_() instanceof FocusPack) {
                provider = new SimpleMenuProvider((id, inventory, p) ->
                        new FocusPackContainer(id, inventory, FocusBagItemHandler.get(bag), bag),
                        Component.m_237115_(bag.m_41778_()));
            }
            NetworkHooks.openScreen(player, provider, buffer -> {});
        });
        ctx.get().setPacketHandled(true);
    }
}
