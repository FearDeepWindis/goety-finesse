package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.items.magic.EsotericTesseract;
import com.goetyfocusrevert.util.TesseractServants;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 方匣自己没有覆写 inventoryTick，所以挂在基类 Item 上，
 * 只在物品是 EsotericTesseract 时按秒跑一次 {@link TesseractServants#tick}。
 */
@Mixin(Item.class)
public class TesseractTickMixin {

    @Inject(method = "m_6883_", at = @At("HEAD"))
    private void goetyfocusrevert$tickStoredServants(ItemStack stack, Level level, Entity entity, int slot, boolean selected,
                                                     CallbackInfo ci) {
        if (level == null || level.f_46443_ || entity == null) {
            return;
        }
        if (!(stack.m_41720_() instanceof EsotericTesseract)) {
            return;
        }
        if (entity.f_19797_ % 20 != 0) {
            return;
        }
        TesseractServants.tick(stack);
    }
}
