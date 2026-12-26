package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.utils.TotemFinder;
import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.util.WandBagStore;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A focus bag stored inside a wand wins every "which focus bag is the player using" lookup,
 * so C key, the X focus wheel, focus reservation and Goety's own packets all use it first.
 */
@Mixin(TotemFinder.class)
public abstract class TotemFinderMixin {

    @Inject(method = "findBag", at = @At("HEAD"), cancellable = true)
    private static void goetyfocusrevert$preferWandBag(Player player, CallbackInfoReturnable<ItemStack> cir) {
        try {
            ItemStack bag = WandBagStore.findBagInWand(player);
            if (!bag.m_41619_()) {
                cir.setReturnValue(bag);
            }
        } catch (Throwable t) {
            GoetyFocusRevert.LOGGER.error("[goetyfocusrevert] failed to read wand-stored focus bag", t);
        }
    }
}
