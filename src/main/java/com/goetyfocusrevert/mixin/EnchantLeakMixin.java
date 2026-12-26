package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.items.magic.EsotericTesseract;
import com.goetyfocusrevert.enchant.TesseractEnchantment;
import net.minecraft.world.item.BookItem;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * 把四枚方匣附魔锁死在方匣与附魔书上。
 *
 * <p>附魔台（以及附魔台同源的随机附魔战利品、图书管理员交易）挑附魔走的是
 * {@link EnchantmentHelper#m_44817_(int, ItemStack, boolean)}，它在字节码里只按
 * {@code EnchantmentCategory} 过滤，<b>从不调用 {@code Enchantment#m_6081_(ItemStack)}</b>。
 * 四枚附魔类别是 {@code BREAKABLE}，所以工具、盔甲都会被给出这些附魔。
 * 铁砧与 /enchant 都走 {@code m_6081_}，那边已经被覆写挡住，不用在这里管。</p>
 *
 * <p>这里在结果返回前把「不是方匣、也不是书」的物品的候选列表里属于
 * {@link TesseractEnchantment} 的条目去掉；方匣本身（附魔台直接附魔）和书
 * （附魔台给书附魔、村民交易附魔书）不受影响。</p>
 */
@Mixin(EnchantmentHelper.class)
public class EnchantLeakMixin {

    static {
        LoggerFactory.getLogger("goetyfocusrevert").info("[goetyfocusrevert] EnchantLeakMixin applied to EnchantmentHelper");
    }

    @Inject(method = "m_44817_", at = @At("RETURN"))
    private static void goetyfocusrevert$onlyOnTesseract(int power, ItemStack stack, boolean allowTreasure,
                                                         CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        List<EnchantmentInstance> candidates = cir.getReturnValue();
        if (candidates == null || candidates.isEmpty()) {
            return;
        }
        if (stack != null) {
            Item item = stack.m_41720_();
            if (item instanceof EsotericTesseract || item instanceof BookItem || item instanceof EnchantedBookItem) {
                return;
            }
        }
        candidates.removeIf(instance -> instance.f_44947_ instanceof TesseractEnchantment);
    }
}
