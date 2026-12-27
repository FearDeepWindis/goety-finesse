package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.api.entities.IMobCrafter;
import com.Polarice3.Goety.common.entities.ai.MobCraftingGoal;
import com.goetyfocusrevert.util.WorkstationCompat;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets Goety crafting goals (Vindicator Chef, Crusher, Piglin Forger and
 * MobSingleCraftingGoal subclasses) accept container upgrades that provide a
 * crafting table, anvil or stonecutter as usable crafting stations.
 */
@Mixin(MobCraftingGoal.class)
public abstract class MobCraftingGoalMixin {

    @Shadow
    public Mob mob;

    @Shadow
    public BlockPos craftTable;

    @Shadow
    public abstract List<Mob> getNearbyCraftTableUsers(Level level, AABB aabb, BlockPos blockPos);

    @Redirect(method = "m_8045_", at = @At(value = "INVOKE",
            target = "Lcom/Polarice3/Goety/api/entities/IMobCrafter;isCraftTable(Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean goetyfocusrevert$useUpgradedCraftTable(IMobCrafter crafter, BlockState state) {
        return WorkstationCompat.isCraftTable(this.mob == null ? null : this.mob.m_9236_(), this.craftTable, state, crafter);
    }

    @Inject(method = "findCraftTable", at = @At("RETURN"), cancellable = true)
    private void goetyfocusrevert$findUpgradedCraftTable(CallbackInfoReturnable<BlockPos> cir) {
        if (cir.getReturnValue() != null || this.mob == null || !(this.mob instanceof IMobCrafter)) {
            return;
        }
        Level level = this.mob.m_9236_();
        IMobCrafter crafter = (IMobCrafter) (Object) this.mob;
        int i = 8;
        int j = 1;
        int k = 0;
        while (k <= j) {
            for (int l = 0; l < i; ++l) {
                int i1 = 0;
                while (i1 <= l) {
                    int j1 = i1 < l && i1 > -l ? l : 0;
                    while (j1 <= l) {
                        BlockPos candidate = this.mob.m_20183_().m_7918_(i1, k - 1, j1);
                        BlockState state = level.m_8055_(candidate);
                        if (WorkstationCompat.isCraftTable(level, candidate, state, crafter)
                                && this.getNearbyCraftTableUsers(level, new AABB(candidate).m_82400_(4.0), candidate).isEmpty()) {
                            cir.setReturnValue(candidate);
                            return;
                        }
                        j1 = j1 > 0 ? -j1 : 1 - j1;
                    }
                    i1 = i1 > 0 ? -i1 : 1 - i1;
                }
            }
            k = k > 0 ? -k : 1 - k;
        }
    }
}
