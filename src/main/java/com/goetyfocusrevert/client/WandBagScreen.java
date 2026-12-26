package com.goetyfocusrevert.client;

import com.goetyfocusrevert.menu.WandBagMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * Old wand GUI (goety's wand.png) with the title renamed to "储存聚晶包" and the single
 * old focus slot now holding a Focus Bag / Focus Pack item.
 */
public class WandBagScreen extends AbstractContainerScreen<WandBagMenu> {

    private static final ResourceLocation GUI_TEXTURES = new ResourceLocation("goety", "textures/gui/container/wand.png");

    public WandBagScreen(WandBagMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void m_7856_() {
        super.m_7856_();
        this.f_97728_ = (this.f_97726_ - this.f_96547_.m_92852_((FormattedText) this.f_96539_)) / 2;
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.m_280273_(graphics);
        super.m_88315_(graphics, mouseX, mouseY, partialTicks);
        this.m_280072_(graphics, mouseX, mouseY);
    }

    @Override
    protected void m_7286_(GuiGraphics graphics, float partialTicks, int x, int y) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        if (this.f_96541_ != null) {
            int i = (this.f_96543_ - this.f_97726_) / 2;
            int j = (this.f_96544_ - this.f_97727_) / 2;
            graphics.m_280218_(GUI_TEXTURES, i, j, 0, 0, this.f_97726_, this.f_97727_);
        }
    }
}
