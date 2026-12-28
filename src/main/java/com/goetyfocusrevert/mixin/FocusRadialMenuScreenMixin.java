package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.client.gui.radial.GenericRadialMenu;
import com.Polarice3.Goety.client.gui.radial.ItemStackRadialMenuItem;
import com.Polarice3.Goety.client.gui.radial.TextRadialMenuItem;
import com.Polarice3.Goety.client.gui.screen.inventory.FocusRadialMenuScreen;
import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import com.Polarice3.Goety.utils.TotemFinder;
import com.Polarice3.Goety.utils.WandUtil;
import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import com.goetyfocusrevert.client.FocusBagActionItem;
import com.goetyfocusrevert.client.FocusSlotRadialItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * 把法术圆盘（X 键）恢复成 2.5.60.x 的样子：
 *  - 列出聚晶袋（从第 1 格起）与背包里所有聚晶，点一个就与魔杖内部槽互换；
 *  - 找回被新版隐藏掉的「放入聚晶袋 / 提取」两个文字按钮。
 *
 * 注入点是 render 里即将 menu.draw 的那次调用：到这里新版的界面内容已经算完，
 * 我们取消它、用自己的旧版条目重画一遍（两个按钮的回包旧实现由 CAddFocus*PacketMixin 提供）。
 *
 * 注意：新版 render 在同一个方法里就把 needsRecheckStacks 置回 false，
 * 所以这里不能依赖那个字段，必须每帧自己重建条目——重建的代价只是十几个小对象。
 */
@Mixin(FocusRadialMenuScreen.class)
public abstract class FocusRadialMenuScreenMixin {

    @Shadow
    @Final
    private GenericRadialMenu menu;

    @Shadow
    @Final
    private List<ItemStackRadialMenuItem> cachedMenuItems;

    @Shadow
    private boolean needsRecheckStacks;

    @Unique
    private TextRadialMenuItem goetyfocusrevert$insert;

    @Unique
    private TextRadialMenuItem goetyfocusrevert$extract;

    @Inject(
            method = "m_88315_",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/client/gui/radial/GenericRadialMenu;draw(Lnet/minecraft/client/gui/GuiGraphics;FII)V"
            ),
            cancellable = true
    )
    private void goetyfocusrevert$renderOldWheel(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (GoetyFocusRevertConfig.FOCUS_RESTORE_VANILLA.get()) {
            return;
        }
        if (this.menu == null) {
            return;
        }
        Player player = Minecraft.m_91087_().f_91074_;
        if (player == null) {
            ci.cancel();
            return;
        }

        try {
            goetyfocusrevert$draw(graphics, mouseX, mouseY, partialTicks, player);
        } catch (Throwable t) {
            // 宁可少画一个圆盘，也不能让客户端崩掉
            GoetyFocusRevert.LOGGER.error("[goetyfocusrevert] failed to render the focus wheel, falling back to an empty wheel", t);
        }
        ci.cancel();
    }

    @Unique
    private void goetyfocusrevert$draw(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, Player player) {
        ItemStack bag = TotemFinder.findBag(player);
        IItemHandler bagHandler = bag != null && bag.m_41613_() > 0 ? FocusBagItemHandler.get(bag) : null;
        ItemStack wand = WandUtil.findWand(player);
        ItemStack wandFocus = WandUtil.findFocus(player);

        this.cachedMenuItems.clear();

        if (bagHandler != null) {
            // 旧版从第 1 格开始（第 0 格留给魔杖本身用），空格也占位，只是不可见
            for (int i = 1; i < bagHandler.getSlots(); i++) {
                ItemStack inSlot = bagHandler.getStackInSlot(i);
                FocusSlotRadialItem item = new FocusSlotRadialItem(
                        this.menu, i, inSlot, Component.m_237115_("tooltip.goety.focusBag.empty"), true);
                item.setVisible(inSlot != null && inSlot.m_41613_() > 0);
                this.cachedMenuItems.add(item);
            }
        }

        Inventory inventory = player.m_150109_();
        for (int i = 0; i < inventory.m_6643_(); i++) {
            ItemStack inSlot = inventory.m_8020_(i);
            if (inSlot != null && inSlot.m_41720_() instanceof IFocus) {
                FocusSlotRadialItem item = new FocusSlotRadialItem(
                        this.menu, i, inSlot, Component.m_237115_("tooltip.goety.focusBag.empty"), false);
                item.setVisible(inSlot.m_41613_() > 0);
                this.cachedMenuItems.add(item);
            }
        }

        if (this.goetyfocusrevert$insert == null) {
            this.goetyfocusrevert$insert = new FocusBagActionItem(
                    this.menu, Component.m_237115_("tooltip.goety.focusBag.bag"), false);
            this.goetyfocusrevert$extract = new FocusBagActionItem(
                    this.menu, Component.m_237115_("tooltip.goety.focusBag.extract"), true);
        }

        this.menu.clear();
        this.menu.addAll(this.cachedMenuItems);
        this.menu.add(this.goetyfocusrevert$insert);
        this.menu.add(this.goetyfocusrevert$extract);
        this.needsRecheckStacks = false;

        boolean anyHiddenSlot = false;
        for (ItemStackRadialMenuItem item : this.cachedMenuItems) {
            if (!item.isVisible()) {
                anyHiddenSlot = true;
                break;
            }
        }

        boolean hasWand = wand != null && !wand.m_41619_();
        boolean hasWandFocus = wandFocus != null && !wandFocus.m_41619_();
        boolean hasAddButton = anyHiddenSlot && hasWand;

        this.goetyfocusrevert$insert.setVisible(
                hasAddButton && bagHandler != null && TotemFinder.hasEmptyBagSpace(player) && hasWandFocus);
        this.goetyfocusrevert$extract.setVisible(hasWandFocus && goetyfocusrevert$hasFreeSlot(player));

        this.menu.setCentralItem(hasWandFocus ? wandFocus : ItemStack.f_41583_);
        this.menu.draw(graphics, partialTicks, mouseX, mouseY);
    }

    @Unique
    private boolean goetyfocusrevert$hasFreeSlot(Player player) {
        Inventory inventory = player.m_150109_();
        for (int i = 0; i < inventory.m_6643_(); i++) {
            if (inventory.m_8020_(i).m_41619_()) {
                return true;
            }
        }
        return false;
    }
}
