package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.blocks.entities.NecroBrazierBlockEntity;
import com.goetyfocusrevert.capability.NecroBrazierItemHandler;
import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Replaces the Necro Brazier's raw InvWrapper ITEM_HANDLER capability with a
 * handler whose simulate and execute results agree, preventing hopper
 * upgrades (and similar simulate-then-extract logistics) from destroying items.
 */
@Mixin(NecroBrazierBlockEntity.class)
public abstract class NecroBrazierHopperMixin {

    @Unique
    private final LazyOptional<IItemHandler> goetyfinesse$itemHandler = LazyOptional.of(
            () -> new NecroBrazierItemHandler((NecroBrazierBlockEntity) (Object) this));

    @Inject(method = "getCapability", at = @At("HEAD"), cancellable = true, remap = false)
    private <T> void goetyfinesse$safeItemHandler(Capability<T> cap, Direction side,
                                                  CallbackInfoReturnable<LazyOptional<T>> cir) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            cir.setReturnValue(this.goetyfinesse$itemHandler.cast());
        }
    }

    @Inject(method = "invalidateCaps", at = @At("TAIL"), remap = false)
    private void goetyfinesse$invalidateSafeHandler(CallbackInfo ci) {
        this.goetyfinesse$itemHandler.invalidate();
    }
}
