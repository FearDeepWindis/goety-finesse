package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.items.magic.EsotericTesseract;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 让奥术方匣能在附魔台上直接附魔。
 *
 * <p>方匣本身没有覆写附魔价值，原版 {@code Item#m_6473_} 返回 0，附魔台一算就跳过它；
 * 这个值继承自 {@code Item} 而非方匣类，所以 mixin 挂在基类上按实例类型判断。
 * {@code m_8120_}（isEnchantable）也一并显式放行。</p>
 */
@Mixin(Item.class)
public class TesseractTableMixin {

    @Inject(method = "m_6473_", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$tesseractEnchantValue(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this instanceof EsotericTesseract) {
            cir.setReturnValue(GoetyFocusRevertConfig.TESSERACT_ENCHANTABILITY.get());
        }
    }

    @Inject(method = "m_8120_", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$tesseractEnchantable(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof EsotericTesseract) {
            cir.setReturnValue(true);
        }
    }
}
