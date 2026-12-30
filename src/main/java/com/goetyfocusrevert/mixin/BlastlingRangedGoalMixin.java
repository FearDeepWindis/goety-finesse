package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.entities.neutral.ender.AbstractBlastling;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.Polarice3.Goety.common.entities.neutral.ender.AbstractBlastling$BlastlingRangedGoal")
public abstract class BlastlingRangedGoalMixin {

    @Shadow
    @Final
    private AbstractBlastling mob;

    @Shadow
    private LivingEntity target;

    @Shadow
    private int totalShots;

    @Shadow
    private int shots;

    @Inject(method = "m_8036_", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$kiteCanUse(CallbackInfoReturnable<Boolean> cir) {
        if (!GoetyFocusRevertConfig.ENDERLING_BLASTLING_KITE.get()) {
            return;
        }
        if (this.mob.mobHurtTime > 0 || this.mob.attackCoolTick > 0 || this.mob.isHiding()) {
            return;
        }
        LivingEntity livingentity = this.mob.m_5448_();
        if (livingentity != null && livingentity.m_6084_() && this.mob.m_142582_(livingentity)) {
            this.totalShots = this.mob.m_217043_().m_216332_(1, 4) * 2;
            this.target = livingentity;
            cir.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(method = "m_8045_", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$kiteCanContinue(CallbackInfoReturnable<Boolean> cir) {
        if (!GoetyFocusRevertConfig.ENDERLING_BLASTLING_KITE.get()) {
            return;
        }
        if (this.target != null && this.target.m_6084_()
                && this.mob.m_142582_(this.target)
                && !this.mob.isHiding() && this.shots < this.totalShots
                && this.mob.mobHurtTime <= 0) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }

    @Redirect(
            method = "m_8037_",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/ai/navigation/PathNavigation;m_5624_(Lnet/minecraft/world/entity/Entity;D)Z"
            )
    )
    private boolean goetyfocusrevert$keepFleePath(PathNavigation navigation, Entity target, double speed) {
        if (GoetyFocusRevertConfig.ENDERLING_BLASTLING_KITE.get() && this.mob.isFleeing) {
            return false;
        }
        return navigation.m_5624_(target, speed);
    }

    @Redirect(
            method = "m_8037_",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/ai/navigation/PathNavigation;m_26573_()V"
            )
    )
    private void goetyfocusrevert$keepFleeNavigation(PathNavigation navigation) {
        if (!GoetyFocusRevertConfig.ENDERLING_BLASTLING_KITE.get() || !this.mob.isFleeing) {
            navigation.m_26573_();
        }
    }
}
