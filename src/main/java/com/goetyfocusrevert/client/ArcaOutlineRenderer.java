package com.goetyfocusrevert.client;

import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.RenderBlockUtils;
import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.util.ArcaReviveHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;

/**
 * 手持方舟指针时，在当前世界用蓝色立方体标出指针已选定的复活方块，
 * 与指路石绑定方块时显示黄色立方体的行为对应。
 */
@Mod.EventBusSubscriber(modid = GoetyFocusRevert.MODID, value = Dist.CLIENT)
public final class ArcaOutlineRenderer {

    private static final ColorUtil ARCA_POINT_COLOR = new ColorUtil(0x4DA6FF);

    private ArcaOutlineRenderer() {
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        if (player == null) {
            return;
        }
        Level level = player.m_9236_();
        if (level == null) {
            return;
        }
        Map<BlockPos, ColorUtil> cubes = new HashMap<>();
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.m_21120_(hand);
            if (!ArcaReviveHelper.isCompass(stack) || !ArcaReviveHelper.hasSelectedPos(stack)) {
                continue;
            }
            BlockPos pos = ArcaReviveHelper.getSelectedPos(stack);
            ResourceLocation dimension = ArcaReviveHelper.getSelectedDimension(stack);
            if (pos != null && dimension != null
                    && dimension.equals(level.m_46472_().m_135782_())) {
                cubes.put(pos, ARCA_POINT_COLOR);
            }
        }
        if (!cubes.isEmpty()) {
            PoseStack matrix = event.getPoseStack();
            RenderBlockUtils.renderColourCubes(matrix, event.getCamera().m_90583_(), cubes, 1.0f, 1.0f);
        }
    }
}
