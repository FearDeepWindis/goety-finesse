package com.goetyfocusrevert.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

import java.lang.reflect.Method;

/**
 * Stores the Whispering Focus enchantment values (Duration/Potency) that a
 * Whisperer/Wavewhisperer inherited at summon time. The values live in the
 * entity's Forge persistent data so they survive saving and are copied along
 * a Whisperer -> Wavewhisperer conversion.
 *
 * Values are kept in the same units Goety's Overgrowth/Entangling spells use:
 * {@code duration = spell duration + Duration levels} (no +1 here),
 * {@code potency = spell potency + Potency levels}.
 */
public final class WhispererVineData {

    public static final String TAG_DURATION = "GoetyFinesseWhispererVineDuration";
    public static final String TAG_POTENCY = "GoetyFinesseWhispererVinePotency";

    private static Method persistentDataMethod;

    private WhispererVineData() {
    }

    public static void set(Entity entity, int duration, int potency) {
        CompoundTag data = persistentData(entity);
        if (data != null) {
            data.m_128405_(TAG_DURATION, duration);
            data.m_128405_(TAG_POTENCY, potency);
        }
    }

    public static int getDuration(Entity entity) {
        CompoundTag data = persistentData(entity);
        return data == null ? 0 : data.m_128451_(TAG_DURATION);
    }

    public static int getPotency(Entity entity) {
        CompoundTag data = persistentData(entity);
        return data == null ? 0 : data.m_128451_(TAG_POTENCY);
    }

    public static void copy(Entity from, Entity to) {
        set(to, getDuration(from), getPotency(from));
    }

    private static CompoundTag persistentData(Entity entity) {
        if (entity == null) {
            return null;
        }
        try {
            if (persistentDataMethod == null) {
                persistentDataMethod = Entity.class.getMethod("getPersistentData");
            }
            Object result = persistentDataMethod.invoke(entity);
            if (result instanceof CompoundTag tag) {
                return tag;
            }
        } catch (Throwable ignored) {
            // Forge adds getPersistentData to Entity at runtime; outside Forge there is nothing to read.
        }
        return null;
    }
}
