package com.goetyfocusrevert.util;

import com.Polarice3.Goety.common.items.magic.EsotericTesseract;
import com.goetyfocusrevert.enchant.ModEnchantments;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.registries.RegistryObject;

/**
 * 方匣的容量与占格计算，带附魔修正。
 *
 * <p>原版 Goety 把「一只仆从占几个格」写死在 {@code getServantsInTesseract} 里
 * （小型 2、中型 4、大型 = 全部容量），这里给同一套规则加上两个附魔的修正。
 */
public final class TesseractCosts {

    /** 扩容附魔每级提升基础容量的百分比。 */
    public static final int CAPACITY_PERCENT_PER_LEVEL = 50;

    /** 减负附魔每级减少基础占格的百分比。 */
    public static final int LIGHTNESS_PERCENT_PER_LEVEL = 25;

    private TesseractCosts() {
    }

    /** 读某枚附魔在物品上的等级；注册表还没就绪时返回 0。 */
    public static int level(ItemStack stack, RegistryObject<Enchantment> enchantment) {
        if (stack == null || stack.m_41619_()) {
            return 0;
        }
        Enchantment value = enchantment.get();
        if (value == null) {
            return 0;
        }
        return EnchantmentHelper.m_44843_(value, stack);
    }

    /** 配置文件里的基础容量（扩容按百分比叠在它上面）。 */
    public static int baseCapacity() {
        return com.Polarice3.Goety.config.ItemConfig.TesseractCapacity.get();
    }

    /** 带「扩容」加成的总容量：基础容量 × (1 + 50% × 等级)。 */
    public static int capacity(ItemStack stack) {
        int base = baseCapacity();
        int percent = CAPACITY_PERCENT_PER_LEVEL * level(stack, ModEnchantments.TESSERACT_CAPACITY);
        return Math.max(1, (base * (100 + percent) + 50) / 100);
    }

    /** 把原版占格按「减负」等级缩小：每级减 25%，向上取整，最少 1 格。 */
    public static int reduced(ItemStack stack, int baseCost) {
        int levels = level(stack, ModEnchantments.TESSERACT_LIGHTNESS);
        if (levels <= 0 || baseCost <= 0) {
            return baseCost;
        }
        int percent = Math.max(0, 100 - LIGHTNESS_PERCENT_PER_LEVEL * levels);
        return Math.max(1, (baseCost * percent + 99) / 100);
    }

    /** 单只仆从的占格：大型 = 基础容量，中型 4，小型 2，其余 1，再按「减负」缩小。 */
    public static int costOf(ItemStack stack, Mob mob) {
        int base;
        if (EsotericTesseract.isLarge(mob)) {
            base = baseCapacity();
        } else if (EsotericTesseract.isMedium(mob)) {
            base = 4;
        } else if (EsotericTesseract.isSmall(mob)) {
            base = 2;
        } else {
            base = 1;
        }
        return reduced(stack, base);
    }

    /** 与 {@code EsotericTesseract.getServantsInTesseract} 等价，但占格带附魔修正。 */
    public static int total(ItemStack stack) {
        CompoundTag tag = stack.m_41783_();
        if (tag == null) {
            return 0;
        }
        int sum = 0;
        for (String key : tag.m_128431_()) {
            if (!key.contains("Servant")) {
                continue;
            }
            CompoundTag servant = tag.m_128469_(key);
            int base;
            if (servant.m_128441_(EsotericTesseract.HUGE)) {
                base = baseCapacity();
            } else if (servant.m_128441_(EsotericTesseract.LARGE)) {
                base = 4;
            } else if (servant.m_128441_(EsotericTesseract.BIG)) {
                base = 2;
            } else {
                base = 1;
            }
            sum += reduced(stack, base);
        }
        return sum;
    }
}
