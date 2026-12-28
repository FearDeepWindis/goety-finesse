package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 新版把「魔杖里存着哪把聚晶」拆成了两层：内部槽（旧）+ resolvedFocus 缓存（新）。
 * <ul>
 *   <li>掐掉 setResolvedFocus 的唯一写入点后，resolvedFocus 永远是 EMPTY，
 *       IWand.getFocus 就只会返回内部槽 —— 读取侧整体回到旧语义，不必逐个去改 WandUtil/DarkWand。</li>
 *   <li>DarkWand.inventoryTick 里「魔杖里的聚晶要不要 tick」的新条件是
 *       {@code isResolvedInBag()}；既然不再有预约，就让它等价于「内部槽非空」，与旧版判断一致。</li>
 * </ul>
 */
@Mixin(SoulUsingItemHandler.class)
public abstract class SoulUsingItemHandlerMixin {

    @Inject(method = "setResolvedFocus", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$blockReservation(ItemStack focus, long time, boolean inBag, CallbackInfo ci) {
        if (GoetyFocusRevertConfig.FOCUS_RESTORE_VANILLA.get()) {
            return;
        }
        ci.cancel();
    }

    @Inject(method = "isResolvedInBag", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$legacyInBagFlag(CallbackInfoReturnable<Boolean> cir) {
        if (GoetyFocusRevertConfig.FOCUS_RESTORE_VANILLA.get()) {
            return;
        }
        SoulUsingItemHandler self = (SoulUsingItemHandler) (Object) this;
        cir.setReturnValue(!self.getSlot().m_41619_());
    }
}
