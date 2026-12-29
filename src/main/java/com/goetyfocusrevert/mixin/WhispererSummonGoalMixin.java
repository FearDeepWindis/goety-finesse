package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.entities.ally.Whisperer;
import com.Polarice3.Goety.common.entities.neutral.AbstractMonolith;
import com.Polarice3.Goety.common.entities.projectiles.EntangleVines;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.WandUtil;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import com.goetyfocusrevert.util.WhispererVineData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import com.Polarice3.Goety.utils.MathHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Reimplements Whisperer$SummonGoal's tick so the feature can:
 *  - optionally remove the empty cast and normalize the three spell weights;
 *  - give a Wild-Robe-upgraded Whisperer/Wavewhisperer a second random spell
 *    (one of the remaining two, never the same as the primary) cast together
 *    with the primary spell;
 *  - pass the Whispering Focus Duration/Potency snapshot to summoned vines.
 */
@Mixin(targets = "com.Polarice3.Goety.common.entities.ally.Whisperer$SummonGoal")
public abstract class WhispererSummonGoalMixin {

    @Shadow
    public Whisperer whisperer;

    @Shadow
    public LivingEntity target;

    @Shadow
    public int type;

    @Unique
    private int goetyfinesse$extraType;

    @Unique
    private boolean goetyfinesse$extraSoundPlayed;

    @Inject(method = "m_8041_", at = @At("TAIL"))
    private void goetyfinesse$resetExtraOnStart(CallbackInfo ci) {
        this.goetyfinesse$extraType = 0;
        this.goetyfinesse$extraSoundPlayed = false;
    }

    @Inject(method = "m_8037_", at = @At("HEAD"), cancellable = true)
    private void goetyfinesse$tickSummon(CallbackInfo ci) {
        ci.cancel();
        Whisperer w = this.whisperer;
        if (this.target != null) {
            if (this.target.m_20270_(w) > 13.0f) {
                w.m_21573_().m_5624_(this.target, 1.0);
            } else {
                MobUtil.instaLook(w, this.target);
                w.m_21573_().m_26573_();
                int spellTime = 0;
                int cooldown = MathHelper.secondsToTicks(1);
                if (!w.isSummoning()) {
                    this.type = goetyfinesse$choosePrimary(w);
                    this.goetyfinesse$extraType = goetyfinesse$chooseExtra(w, this.type);
                    this.goetyfinesse$extraSoundPlayed = false;
                    w.setSummoning(true);
                } else {
                    int duration = goetyfinesse$duration(w);
                    int potency = goetyfinesse$potency(w);
                    if (this.type == 1) {
                        spellTime = 34;
                        if (w.getCurrentAnimation() != w.getAnimationState(Whisperer.SUMMON)) {
                            w.setAnimationState(Whisperer.SUMMON);
                            w.m_5496_(((WhispererAccessor) w).goetyfinesse$getSummonSound(),
                                    w.m_6100_(), w.m_6100_());
                        }
                        if (w.summonTick == 20) {
                            goetyfinesse$summonTraps(w, this.target, duration);
                        }
                        cooldown = spellTime + MathHelper.secondsToTicks(1);
                    } else if (this.type == 2) {
                        spellTime = 63;
                        if (w.getCurrentAnimation() != w.getAnimationState(Whisperer.SUMMON_POISON)) {
                            w.setAnimationState(Whisperer.SUMMON_POISON);
                            w.m_5496_(((WhispererAccessor) w).goetyfinesse$getSummonPoisonSound(),
                                    w.m_6100_(), w.m_6100_());
                        }
                        if (w.summonTick == 20 || w.summonTick == 50) {
                            goetyfinesse$summonTurrets(w, this.target, duration, potency, w.summonTick == 20);
                        }
                        cooldown = spellTime + MathHelper.secondsToTicks(1.4f);
                    } else if (this.type == 3) {
                        spellTime = 74;
                        if (w.getCurrentAnimation() != w.getAnimationState(Whisperer.SUMMON_THORNS)) {
                            w.setAnimationState(Whisperer.SUMMON_THORNS);
                            w.m_5496_(((WhispererAccessor) w).goetyfinesse$getSummonThornsSound(),
                                    w.m_6100_(), w.m_6100_());
                        }
                        if (w.summonTick == 44) {
                            w.m_5496_(((WhispererAccessor) w).goetyfinesse$getSummonThornsSound(),
                                    w.m_6100_(), w.m_6100_());
                        }
                        if (w.summonTick == 46) {
                            goetyfinesse$summonEntangle(w, this.target, duration);
                        }
                        cooldown = spellTime + MathHelper.secondsToTicks(0.1f);
                    }

                    int extra = this.goetyfinesse$extraType;
                    if (extra != 0) {
                        if (!this.goetyfinesse$extraSoundPlayed) {
                            this.goetyfinesse$extraSoundPlayed = true;
                            if (extra != 3) {
                                w.m_5496_(goetyfinesse$spellSound(w, extra), w.m_6100_(), w.m_6100_());
                            }
                        }
                        int extraTime = goetyfinesse$spellTime(extra);
                        int extraCooldown = goetyfinesse$spellCooldown(extra);
                        if (extra == 1 && w.summonTick == 20) {
                            goetyfinesse$summonTraps(w, this.target, duration);
                        } else if (extra == 2 && (w.summonTick == 20 || w.summonTick == 50)) {
                            goetyfinesse$summonTurrets(w, this.target, duration, potency, w.summonTick == 20);
                        } else if (extra == 3) {
                            if (w.summonTick == 44) {
                                w.m_5496_(((WhispererAccessor) w).goetyfinesse$getSummonThornsSound(),
                                        w.m_6100_(), w.m_6100_());
                            }
                            if (w.summonTick == 46) {
                                goetyfinesse$summonEntangle(w, this.target, duration);
                            }
                        }
                        spellTime = Math.max(spellTime, extraTime);
                        cooldown = Math.max(cooldown, extraCooldown);
                    }

                    if (this.type < 1 || spellTime > 0 && w.summonTick >= spellTime) {
                        w.setSummoning(false);
                        w.summonTick = 0;
                        w.summonCool = cooldown;
                        this.goetyfinesse$extraType = 0;
                        this.goetyfinesse$extraSoundPlayed = false;
                    }
                }
            }
        } else {
            w.setSummoning(false);
            w.summonTick = 0;
            this.goetyfinesse$extraType = 0;
        }
    }

    @Unique
    private int goetyfinesse$choosePrimary(Whisperer w) {
        RandomSource random = w.m_217043_();
        if (GoetyFocusRevertConfig.WHISPERER_REMOVE_EMPTY_CAST.get()) {
            int roll = random.m_188503_(612);
            if (roll < 384) {
                return 1;
            }
            if (roll < 473) {
                return 2;
            }
            return 3;
        }
        boolean first = random.m_188499_();
        float chance = random.m_188501_();
        if (first) {
            if (chance >= 0.5f) {
                return 1;
            }
            if (chance >= 0.35f) {
                return 3;
            }
            if (chance >= 0.15f) {
                return 2;
            }
        } else {
            if (chance >= 0.75f) {
                return 3;
            }
            if (chance >= 0.15f) {
                return 1;
            }
            if (chance >= 0.1f) {
                return 2;
            }
        }
        return 0;
    }

    @Unique
    private int goetyfinesse$chooseExtra(Whisperer w, int primary) {
        if (!GoetyFocusRevertConfig.WHISPERER_WILD_ROBE_EXTRA_SPELL.get()) {
            return 0;
        }
        if (!w.isUpgraded() || primary < 1 || primary > 3) {
            return 0;
        }
        boolean firstRemaining = w.m_217043_().m_188499_();
        if (primary == 1) {
            return firstRemaining ? 2 : 3;
        }
        if (primary == 2) {
            return firstRemaining ? 1 : 3;
        }
        return firstRemaining ? 1 : 2;
    }

    @Unique
    private static int goetyfinesse$duration(Whisperer w) {
        return GoetyFocusRevertConfig.WHISPERER_FOCUS_ENCHANTMENTS.get() ? WhispererVineData.getDuration(w) : 0;
    }

    @Unique
    private static int goetyfinesse$potency(Whisperer w) {
        return GoetyFocusRevertConfig.WHISPERER_FOCUS_ENCHANTMENTS.get() ? WhispererVineData.getPotency(w) : 0;
    }

    @Unique
    private static void goetyfinesse$summonTraps(Whisperer w, LivingEntity target, int duration) {
        WhispererAccessor accessor = (WhispererAccessor) w;
        EntityType<? extends AbstractMonolith> vines = accessor.goetyfinesse$getVines();
        int random = w.m_217043_().m_188503_(5);
        Direction direction = Direction.m_122364_(target.m_6080_());
        if (random == 0) {
            WandUtil.summonMinorSquareTrap(w, target, vines, direction, duration);
        } else if (random == 1) {
            WandUtil.summonHallTrap(w, target, vines, duration);
        } else if (random == 2) {
            WandUtil.summonCubeTrap(w, target, vines, duration);
        } else if (random == 3) {
            WandUtil.summonCircleTrap(w, target, vines, direction, duration);
        } else {
            WandUtil.summonSurroundTrap(w, target, vines, duration);
        }
    }

    @Unique
    private static void goetyfinesse$summonTurrets(Whisperer w, LivingEntity target, int duration, int potency,
                                                   boolean left) {
        int x;
        int z;
        if (left) {
            x = (int) (w.getHorizontalLeftLookAngle().f_82479_ * 4.0);
            z = (int) (w.getHorizontalLeftLookAngle().f_82481_ * 4.0);
        } else {
            x = (int) (w.getHorizontalRightLookAngle().f_82479_ * 4.0);
            z = (int) (w.getHorizontalRightLookAngle().f_82481_ * 4.0);
        }
        BlockPos pos = new BlockPos(w.m_20183_().m_7918_(x, 0, z));
        EntityType<? extends AbstractMonolith> poison = ((WhispererAccessor) w).goetyfinesse$getPoison();
        WandUtil.summonTurret(w, BlockFinder.SummonPosition(w, pos), poison, target, duration, potency);
    }

    @Unique
    private static void goetyfinesse$summonEntangle(Whisperer w, LivingEntity target, int duration) {
        EntangleVines entangleVines = new EntangleVines(w.m_9236_(), w, target);
        entangleVines.setDamaging(CuriosFinder.hasWildRobe(w.getTrueOwner()));
        entangleVines.setLifeSpan(entangleVines.getLifeSpan() + MathHelper.secondsToTicks(duration));
        w.m_9236_().m_7967_(entangleVines);
    }

    @Unique
    private static SoundEvent goetyfinesse$spellSound(Whisperer w, int spell) {
        WhispererAccessor accessor = (WhispererAccessor) w;
        if (spell == 2) {
            return accessor.goetyfinesse$getSummonPoisonSound();
        }
        if (spell == 3) {
            return accessor.goetyfinesse$getSummonThornsSound();
        }
        return accessor.goetyfinesse$getSummonSound();
    }

    @Unique
    private static int goetyfinesse$spellTime(int spell) {
        if (spell == 1) {
            return 34;
        }
        if (spell == 2) {
            return 63;
        }
        return 74;
    }

    @Unique
    private static int goetyfinesse$spellCooldown(int spell) {
        if (spell == 1) {
            return 34 + MathHelper.secondsToTicks(1);
        }
        if (spell == 2) {
            return 63 + MathHelper.secondsToTicks(1.4f);
        }
        return 74 + MathHelper.secondsToTicks(0.1f);
    }
}
