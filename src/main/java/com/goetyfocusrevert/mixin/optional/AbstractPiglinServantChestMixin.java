package com.goetyfocusrevert.mixin.optional;

import com.Polarice3.Goety.common.items.WaystoneItem;
import com.goetyfocusrevert.util.ChestCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Goety Ominous piglin servants bind a chest through a Waystone and later
 * validate it with {@code instanceof ChestBlockEntity}. Proxy accessible modded
 * inventories as a chest for binding, and let {@code hasUsableChestLink}
 * accept them as well (used by ExpeditionLootChestGoal / PiglinTravelerServant).
 */
@Mixin(targets = "com.qiuyue.goetyominous.common.entities.ally.neutral.AbstractPiglinServant")
public abstract class AbstractPiglinServantChestMixin {

    @Shadow
    public BlockPos chestPos;

    @Shadow
    public String chestDim;

    @Shadow
    public abstract ResourceKey<Level> getChestLevel();

    @Redirect(method = "m_6071_", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lcom/Polarice3/Goety/common/items/WaystoneItem;getBlockEntity(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private BlockEntity goetyfocusrevert$wrapWaystoneChest(ItemStack stack, Level level) {
        return ChestCompat.toChestProxy(WaystoneItem.getBlockEntity(stack, level));
    }

    @Inject(method = "hasUsableChestLink", at = @At("RETURN"), cancellable = true)
    private void goetyfocusrevert$acceptModdedChestLink(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() || this.chestPos == null || this.chestDim == null) {
            return;
        }
        Level level = ((Entity) (Object) this).m_9236_();
        if (level == null) {
            return;
        }
        if (!this.getChestLevel().equals(level.m_46472_())) {
            return;
        }
        if (ChestCompat.hasInventory(level.m_7702_(this.chestPos))) {
            cir.setReturnValue(true);
        }
    }
}
