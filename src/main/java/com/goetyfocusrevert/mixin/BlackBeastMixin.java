package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.entities.ally.BlackBeast;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.MobUtil;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Configurable Black Beast day-strength thresholds (default 15 / 30 in-game days, replacing
 * Goety's hard-coded 50 / 100 days) and removes the clear-daytime-sunlight restriction so
 * the beast still receives its strength bonuses in daylight.
 *
 * <p>In the 2.5.62.2 bytecode:
 * <ul>
 *   <li>m_7327_ (on-hit): two minecraftDayToTicks calls (50 at ordinal 0, 100 at ordinal 1)
 *       and one isInSunlightNoRain call (the entire debuff/regen-amp block was skipped in
 *       sunlight).</li>
 *   <li>m_8119_ (tick): two minecraftDayToTicks calls (100 at ordinal 0, 50 at ordinal 1)
 *       and one isInSunlightNoRain call guarding the Strength/Resistance buffs.</li>
 * </ul>
 */
@Mixin(BlackBeast.class)
public abstract class BlackBeastMixin {

    @Redirect(
            method = "m_8119_",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/utils/MobUtil;isInSunlightNoRain(Lnet/minecraft/world/entity/LivingEntity;)Z"))
    private boolean goetyfinesse$ignoreSunlightForDayBuff(LivingEntity entity) {
        if (GoetyFocusRevertConfig.BLACK_BEAST_RESTORE_VANILLA.get()) {
            return MobUtil.isInSunlightNoRain(entity);
        }
        return false;
    }

    @Redirect(
            method = "m_8119_",
            at = @At(
                    value = "INVOKE",
                    ordinal = 0,
                    target = "Lcom/Polarice3/Goety/utils/MathHelper;minecraftDayToTicks(I)I"))
    private int goetyfinesse$tickSecondThreshold(int days) {
        if (GoetyFocusRevertConfig.BLACK_BEAST_RESTORE_VANILLA.get()) {
            return MathHelper.minecraftDayToTicks(days);
        }
        return GoetyFocusRevertConfig.blackBeastDayTicks(GoetyFocusRevertConfig.BLACK_BEAST_SECOND_STRENGTH_DAY.get());
    }

    @Redirect(
            method = "m_8119_",
            at = @At(
                    value = "INVOKE",
                    ordinal = 1,
                    target = "Lcom/Polarice3/Goety/utils/MathHelper;minecraftDayToTicks(I)I"))
    private int goetyfinesse$tickFirstThreshold(int days) {
        if (GoetyFocusRevertConfig.BLACK_BEAST_RESTORE_VANILLA.get()) {
            return MathHelper.minecraftDayToTicks(days);
        }
        return GoetyFocusRevertConfig.blackBeastDayTicks(GoetyFocusRevertConfig.BLACK_BEAST_FIRST_STRENGTH_DAY.get());
    }

    @Redirect(
            method = "m_7327_",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/Polarice3/Goety/utils/MobUtil;isInSunlightNoRain(Lnet/minecraft/world/entity/LivingEntity;)Z"))
    private boolean goetyfinesse$ignoreSunlightForHitEffects(LivingEntity entity) {
        if (GoetyFocusRevertConfig.BLACK_BEAST_RESTORE_VANILLA.get()) {
            return MobUtil.isInSunlightNoRain(entity);
        }
        return false;
    }

    @Redirect(
            method = "m_7327_",
            at = @At(
                    value = "INVOKE",
                    ordinal = 0,
                    target = "Lcom/Polarice3/Goety/utils/MathHelper;minecraftDayToTicks(I)I"))
    private int goetyfinesse$hitFirstThreshold(int days) {
        if (GoetyFocusRevertConfig.BLACK_BEAST_RESTORE_VANILLA.get()) {
            return MathHelper.minecraftDayToTicks(days);
        }
        return GoetyFocusRevertConfig.blackBeastDayTicks(GoetyFocusRevertConfig.BLACK_BEAST_FIRST_STRENGTH_DAY.get());
    }

    @Redirect(
            method = "m_7327_",
            at = @At(
                    value = "INVOKE",
                    ordinal = 1,
                    target = "Lcom/Polarice3/Goety/utils/MathHelper;minecraftDayToTicks(I)I"))
    private int goetyfinesse$hitSecondThreshold(int days) {
        if (GoetyFocusRevertConfig.BLACK_BEAST_RESTORE_VANILLA.get()) {
            return MathHelper.minecraftDayToTicks(days);
        }
        return GoetyFocusRevertConfig.blackBeastDayTicks(GoetyFocusRevertConfig.BLACK_BEAST_SECOND_STRENGTH_DAY.get());
    }
}
