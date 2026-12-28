package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.curios.PendantOfHungerItem;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import com.goetyfocusrevert.util.PendantOfHungerHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * 替换饥饿吊坠的腐肉充能/吞食逻辑为灵魂能量充能/喂食，并替换该物品的耐久条与工具提示。
 */
@Mixin(PendantOfHungerItem.class)
public abstract class PendantOfHungerMixin {

    @Inject(method = "m_6883_", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$tick(ItemStack stack, Level level, Entity entity, int slot, boolean selected,
                                       CallbackInfo ci) {
        if (!GoetyFocusRevertConfig.PENDANT_ENABLED.get()) {
            return;
        }
        // 旧的腐肉吸收/吞食逻辑全部取消，改由本模组处理。
        ci.cancel();
        if (level.f_46443_) {
            return;
        }
        if (!(entity instanceof Player player)) {
            return;
        }
        // 只有真正装备在 Curios 槽位里的那一件才生效（同一玩家的背包/手持复制品不触发）。
        ItemStack equipped = CuriosFinder.findCurio(player, ModItems.PENDANT_OF_HUNGER.get());
        if (equipped.m_41619_() || equipped != stack) {
            return;
        }
        PendantOfHungerHelper.serverTick(player, stack, level);
    }

    @Inject(method = "m_7373_", at = @At("TAIL"))
    private void goetyfocusrevert$tooltip(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag,
                                          CallbackInfo ci) {
        if (!GoetyFocusRevertConfig.PENDANT_ENABLED.get()) {
            return;
        }
        PendantOfHungerHelper.appendTooltip(stack, level, tooltip);
    }

    @Inject(method = "m_142522_", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$barVisible(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!GoetyFocusRevertConfig.PENDANT_ENABLED.get()) {
            return;
        }
        cir.setReturnValue(PendantOfHungerHelper.isBarVisible(stack));
    }

    @Inject(method = "m_142158_", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$barWidth(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (!GoetyFocusRevertConfig.PENDANT_ENABLED.get()) {
            return;
        }
        cir.setReturnValue(PendantOfHungerHelper.getBarWidth(stack));
    }

    @Inject(method = "m_142159_", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$barColor(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (!GoetyFocusRevertConfig.PENDANT_ENABLED.get()) {
            return;
        }
        cir.setReturnValue(PendantOfHungerHelper.getBarColor(stack));
    }
}
