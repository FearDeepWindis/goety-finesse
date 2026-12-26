package com.goetyfocusrevert.mixin.optional;

import com.goetyfocusrevert.util.OminousPiglinCompat;
import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Piglin Forger's LootOreGoal moves a whole stack with split() + SimpleContainer.addItem,
 * which destroys the overflow of stacks above 64 (Sophisticated Storage stack upgrades).
 */
@Mixin(targets = "com.qiuyue.goetyominous.common.entities.ally.mobs.PiglinForgerServant$LootOreGoal")
public abstract class PiglinLootOreGoalMixin {

    @Inject(method = "chestInteract", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$safeChestInteract(Container container, CallbackInfo ci) {
        if (OminousPiglinCompat.takeAllFromChest(this, container)) {
            ci.cancel();
        }
    }
}
