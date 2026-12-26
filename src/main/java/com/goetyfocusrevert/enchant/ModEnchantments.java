package com.goetyfocusrevert.enchant;

import com.goetyfocusrevert.GoetyFocusRevert;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** 奥术方匣附魔的注册表（从潮葬迁移，命名空间改为 goetyfocusrevert）。 */
public final class ModEnchantments {

    public static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, GoetyFocusRevert.MODID);

    /** 扩容：每级提升基础容量的 50%。 */
    public static final RegistryObject<Enchantment> TESSERACT_CAPACITY =
            ENCHANTMENTS.register("tesseract_capacity",
                    () -> new TesseractEnchantment(Enchantment.Rarity.UNCOMMON, 3));

    /** 减负：每级减少仆从基础占格的 25%。 */
    public static final RegistryObject<Enchantment> TESSERACT_LIGHTNESS =
            ENCHANTMENTS.register("tesseract_lightness",
                    () -> new TesseractEnchantment(Enchantment.Rarity.RARE, 3));

    /** 回生：方匣里的仆从每秒回最大生命的 1%。 */
    public static final RegistryObject<Enchantment> TESSERACT_RESTORATION =
            ENCHANTMENTS.register("tesseract_restoration",
                    () -> new TesseractEnchantment(Enchantment.Rarity.RARE, 1));

    /** 净化：方匣里的仆从不再带负面状态。 */
    public static final RegistryObject<Enchantment> TESSERACT_PURGE =
            ENCHANTMENTS.register("tesseract_purge",
                    () -> new TesseractEnchantment(Enchantment.Rarity.RARE, 1));

    private ModEnchantments() {
    }
}
