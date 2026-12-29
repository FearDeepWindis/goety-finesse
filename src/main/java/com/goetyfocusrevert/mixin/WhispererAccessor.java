package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.entities.ally.Whisperer;
import com.Polarice3.Goety.common.entities.neutral.AbstractMonolith;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Whisperer.class)
public interface WhispererAccessor {

    @Invoker("getVines")
    EntityType<? extends AbstractMonolith> goetyfinesse$getVines();

    @Invoker("getPoison")
    EntityType<? extends AbstractMonolith> goetyfinesse$getPoison();

    @Invoker("getSummonSound")
    SoundEvent goetyfinesse$getSummonSound();

    @Invoker("getSummonPoisonSound")
    SoundEvent goetyfinesse$getSummonPoisonSound();

    @Invoker("getSummonThornsSound")
    SoundEvent goetyfinesse$getSummonThornsSound();

}
