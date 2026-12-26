package com.goetyfocusrevert.event;

import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.enchant.ModEnchantments;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraftforge.common.util.MutableHashedLinkedMap;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 把奥术方匣附魔书放进原版"工具与实用物品"创造页签，
 * 紧随原版附魔书之后，不再单独创建创造页签。
 */
@Mod.EventBusSubscriber(modid = GoetyFocusRevert.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CreativeTabEvents {

    private static final ResourceLocation TOOLS_AND_UTILITIES = new ResourceLocation("minecraft", "tools_and_utilities");

    private CreativeTabEvents() {
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @SubscribeEvent
    public static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (!TOOLS_AND_UTILITIES.equals(event.getTabKey().m_135782_())) {
            return;
        }

        List<ItemStack> books = List.of(
                bookOf(ModEnchantments.TESSERACT_CAPACITY.get(), 3),
                bookOf(ModEnchantments.TESSERACT_LIGHTNESS.get(), 3),
                bookOf(ModEnchantments.TESSERACT_RESTORATION.get(), 1),
                bookOf(ModEnchantments.TESSERACT_PURGE.get(), 1)
        );

        // 编译 classpath 是不带 Forge AT 的原始 SRG jar，CreativeModeTab.TabVisibility 为 protected，
        // 这里用 raw type 读取条目自带的可见性值，避免源码直接引用该类。
        MutableHashedLinkedMap entries = event.getEntries();
        for (ItemStack book : books) {
            entries.remove(book);
        }

        ItemStack anchor = null;
        Object anchorVisibility = null;
        Object lastKey = null;
        Object lastVisibility = null;
        for (Object rawEntry : entries) {
            Map.Entry entry = (Map.Entry) rawEntry;
            Object key = entry.getKey();
            lastKey = key;
            lastVisibility = entry.getValue();
            if (key instanceof ItemStack stack && stack.m_41720_() instanceof EnchantedBookItem) {
                ListTag enchantments = EnchantedBookItem.m_41163_(stack);
                if (!enchantments.isEmpty()) {
                    CompoundTag first = enchantments.m_128728_(0);
                    String id = first.m_128461_("id");
                    if (id != null && id.startsWith("minecraft:")) {
                        anchor = stack;
                        anchorVisibility = entry.getValue();
                    }
                }
            }
        }

        Object previous = anchor != null ? anchor : lastKey;
        Object visibility = anchor != null ? anchorVisibility : lastVisibility;
        if (previous == null) {
            GoetyFocusRevert.LOGGER.warn("[{}] tools_and_utilities tab was empty; tesseract enchantment books were not added", GoetyFocusRevert.MODID);
            return;
        }

        for (ItemStack book : books) {
            entries.putAfter(previous, book, visibility);
            previous = book;
        }
        GoetyFocusRevert.LOGGER.info("[{}] placed tesseract enchantment books in the tools_and_utilities tab", GoetyFocusRevert.MODID);
    }

    private static ItemStack bookOf(Enchantment enchantment, int level) {
        return EnchantedBookItem.m_41161_(new EnchantmentInstance(enchantment, level));
    }
}
