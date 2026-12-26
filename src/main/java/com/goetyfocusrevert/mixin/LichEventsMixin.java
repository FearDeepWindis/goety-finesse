package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.events.LichEvents;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.SEHelper;
import com.goetyfocusrevert.util.PendantOfHungerHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 巫妖适配：巫妖的饱食度被 Goety 固定为 17 且不显示饥饿条，吊坠喂食对巫妖无效。
 * 改为在巫妖每次完成一次基础回血（{@code LichEvents#onPlayerLichdom} 中扣玩家灵魂处）后，
 * 再消耗吊坠里的灵魂能量（默认 50）追加一次相同回血。是否触发基础回血、回血量仍完全沿用
 * Goety 的 {@code MainConfig.LichSoulHeal / LichHealCost / LichHealAmount} 配置。
 */
@Mixin(value = LichEvents.class, priority = 1000)
public abstract class LichEventsMixin {

    @Redirect(
            method = "onPlayerLichdom",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/utils/SEHelper;decreaseSouls(Lnet/minecraft/world/entity/player/Player;I)V"))
    private static void goetyfocusrevert$pendantLichExtraHeal(Player player, int cost) {
        SEHelper.decreaseSouls(player, cost);
        if (!PendantOfHungerHelper.trySpendForLichExtraHeal(player)) {
            return;
        }
        player.m_5634_(((Double) MainConfig.LichHealAmount.get()).floatValue());
        Level level = player.m_9236_();
        if (level instanceof ServerLevel serverLevel) {
            Vec3 motion = player.m_20184_();
            serverLevel.m_8767_(ParticleTypes.f_235898_, player.m_20208_(0.5), player.m_20187_(),
                    player.m_20262_(0.5), 0, motion.f_82479_ * -0.2, 0.1, motion.f_82481_ * -0.2, 0.5);
        }
    }
}
