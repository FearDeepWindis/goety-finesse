package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.entities.ally.Whisperer;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.spells.wild.WhisperSpell;
import com.Polarice3.Goety.utils.WandUtil;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import com.goetyfocusrevert.util.WhispererVineData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * WhisperSpell adds the +1 to Duration only for the Whisperer's own lifespan.
 * Its summoned vines use Overgrowth/Entangling-style values instead:
 * {@code spellStat.duration + DurationLevels} and
 * {@code spellStat.potency + PotencyLevels}. Store that snapshot on the
 * summoned Whisperer/Wavewhisperer so its later vine casts can use it.
 */
@Mixin(WhisperSpell.class)
public abstract class WhisperSpellMixin {

    @Unique
    private int goetyfinesse$vineDuration;

    @Unique
    private int goetyfinesse$vinePotency;

    @Inject(method = "SpellResult(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lcom/Polarice3/Goety/common/magic/SpellStat;)V",
            at = @At("HEAD"))
    private void goetyfinesse$captureVineEnchantments(ServerLevel worldIn, LivingEntity caster, ItemStack staff,
                                                     SpellStat spellStat, CallbackInfo ci) {
        this.goetyfinesse$vineDuration = 0;
        this.goetyfinesse$vinePotency = 0;
        if (!GoetyFocusRevertConfig.WHISPERER_FOCUS_ENCHANTMENTS.get()) {
            return;
        }
        int duration = spellStat.getDuration();
        int potency = spellStat.getPotency();
        if (WandUtil.enchantedFocus(caster)) {
            potency += WandUtil.getPotencyLevel(caster);
            duration += WandUtil.getLevels(ModEnchantments.DURATION.get(), caster);
        }
        this.goetyfinesse$vineDuration = duration;
        this.goetyfinesse$vinePotency = potency;
    }

    @Redirect(method = "SpellResult(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lcom/Polarice3/Goety/common/magic/SpellStat;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;m_7967_(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean goetyfinesse$tagSummonedWhisperer(ServerLevel level, Entity entity) {
        boolean added = level.m_7967_(entity);
        if (added && entity instanceof Whisperer whisperer) {
            WhispererVineData.set(whisperer, this.goetyfinesse$vineDuration, this.goetyfinesse$vinePotency);
        }
        return added;
    }
}
