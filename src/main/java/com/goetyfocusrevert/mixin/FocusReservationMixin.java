package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.utils.FocusReservation;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 新版 DarkWand.inventoryTick 每 tick 都调 migrateLegacyFocus，把魔杖内部槽里的聚晶
 * 复制进背包并把槽清空（FocusReservation.java:310-334）。这正是旧存档里「魔杖里的聚晶凭空消失」的元凶。
 * 直接掐掉，槽位就保持旧版语义。
 */
@Mixin(FocusReservation.class)
public abstract class FocusReservationMixin {

    @Inject(method = "migrateLegacyFocus", at = @At("HEAD"), cancellable = true)
    private static void goetyfocusrevert$skipLegacyMigration(Player player, ItemStack wand, CallbackInfo ci) {
        if (GoetyFocusRevertConfig.FOCUS_RESTORE_VANILLA.get()) {
            return;
        }
        ci.cancel();
    }
}
