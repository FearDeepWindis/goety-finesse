package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.entities.neutral.ender.AbstractBlastling;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractBlastling.class)
public abstract class AbstractBlastlingMixin {

    @Shadow
    public boolean isFleeing;

    @Inject(method = "startHide", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$skipHideWhileFleeing(CallbackInfo ci) {
        if (GoetyFocusRevertConfig.ENDERLING_BLASTLING_KITE.get() && this.isFleeing) {
            ci.cancel();
        }
    }
}
