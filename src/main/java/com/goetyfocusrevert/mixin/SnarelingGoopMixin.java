package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.entities.projectiles.SnarelingGoop;
import com.goetyfocusrevert.util.EnderlingBindingManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SnarelingGoop.class)
public abstract class SnarelingGoopMixin {

    @Inject(method = "tangleTarget", at = @At("TAIL"))
    private void goetyfocusrevert$tryBindBoss(CallbackInfo ci) {
        SnarelingGoop self = (SnarelingGoop) (Object) this;
        EnderlingBindingManager.tryBind(self.getTarget(), self.getOwner());
    }
}
