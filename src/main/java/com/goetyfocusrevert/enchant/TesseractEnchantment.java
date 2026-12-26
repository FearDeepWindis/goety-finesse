package com.goetyfocusrevert.enchant;

import com.Polarice3.Goety.common.items.magic.EsotericTesseract;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 奥术方匣专用附魔。
 *
 * <p>四枚附魔都只能附在 {@link EsotericTesseract} 上：
 * <ul>
 *   <li>{@code goetyfocusrevert:tesseract_capacity} 扩容 — 每级 +50% 基础容量</li>
 *   <li>{@code goetyfocusrevert:tesseract_lightness} 减负 — 每级让仆从占格减少 25%</li>
 *   <li>{@code goetyfocusrevert:tesseract_restoration} 回生 — 匣内仆从每秒回血</li>
 *   <li>{@code goetyfocusrevert:tesseract_purge} 净化 — 清除匣内仆从负面状态</li>
 * </ul>
 *
 * <p>判断能不能附上去走的是 {@link #m_6081_(ItemStack)}，所以铁砧、命令
 * 都只会把这四枚附魔算在方匣上。
 */
public class TesseractEnchantment extends Enchantment {

    private final int maxLevel;

    public TesseractEnchantment(Rarity rarity, int maxLevel) {
        super(rarity, EnchantmentCategory.BREAKABLE, new EquipmentSlot[0]);
        this.maxLevel = maxLevel;
    }

    @Override
    public int m_6586_() {
        return this.maxLevel;
    }

    @Override
    public boolean m_6081_(ItemStack stack) {
        return stack.m_41720_() instanceof EsotericTesseract;
    }

    @Override
    public int m_6183_(int level) {
        return 5 + (level - 1) * 11;
    }

    @Override
    public int m_6175_(int level) {
        return this.m_6183_(level) + 20;
    }
}
