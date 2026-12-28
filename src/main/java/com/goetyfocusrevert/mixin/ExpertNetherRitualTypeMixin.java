package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.blocks.entities.RitualBlockEntity;
import com.Polarice3.Goety.common.ritual.type.ExpertNetherRitualType;
import com.goetyfocusrevert.util.RitualCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ExpertNetherRitualType.class)
public abstract class ExpertNetherRitualTypeMixin {

    @Inject(method = "getRequirement", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$requirement(RitualBlockEntity tileEntity, Player player, BlockPos pos, Level level,
                                              CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(RitualCompat.expertNetherRequirement(player, pos, level));
    }
}
