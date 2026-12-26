package com.goetyfocusrevert.client;

import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.util.ArcaReviveHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 方舟指针的物品提示：显示已设定的复活点与操作提示。
 */
@Mod.EventBusSubscriber(modid = GoetyFocusRevert.MODID, value = Dist.CLIENT)
public final class ArcaClientEvents {

    private ArcaClientEvents() {
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!ArcaReviveHelper.isCompass(stack)) {
            return;
        }
        if (ArcaReviveHelper.hasSelectedPos(stack)) {
            BlockPos pos = ArcaReviveHelper.getSelectedPos(stack);
            ResourceLocation dimension = ArcaReviveHelper.getSelectedDimension(stack);
            if (pos != null) {
                event.getToolTip().add(Component.m_237110_("tooltip.goety_finesse.arca_revive_point",
                        pos.m_123341_(), pos.m_123342_(), pos.m_123343_(),
                        dimension == null ? "?" : dimension.m_135815_()).m_130940_(ChatFormatting.AQUA));
            }
        }
        event.getToolTip().add(Component.m_237115_("tooltip.goety_finesse.arca_hint").m_130940_(ChatFormatting.GRAY));
    }
}
