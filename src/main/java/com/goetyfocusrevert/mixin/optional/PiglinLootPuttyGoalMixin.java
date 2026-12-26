package com.goetyfocusrevert.mixin.optional;

import com.goetyfocusrevert.util.OminousPiglinCompat;
import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Same overflow issue as LootOreGoal for Piglin Forger's repair-putty goal.
 */
@Mixin(targets = "com.qiuyue.goetyominous.common.entities.ally.mobs.PiglinForgerServant$LootPuttyGoal")
public abstract class PiglinLootPuttyGoalMixin {

    @Inject(method = "chestInteract", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$safeChestInteract(Container container, CallbackInfo ci) {
        if (OminousPiglinCompat.takeAllFromChest(this, container)) {
            ci.cancel();
        }
    }
}
