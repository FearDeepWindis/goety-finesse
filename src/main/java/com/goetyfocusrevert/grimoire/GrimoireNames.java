package com.goetyfocusrevert.grimoire;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

/**
 * Formats grimoire entry names so missing translations never show raw {@code entity.mod.id}
 * translation keys or clutter the list with technical entity types.
 */
public final class GrimoireNames {

    private GrimoireNames() {
    }

    private static String descriptionKey(ResourceLocation key) {
        return "entity." + key.m_135827_() + "." + key.m_135815_();
    }

    public static boolean hasTranslation(EntityType<?> type, ResourceLocation key) {
        String name = type.m_20676_().getString();
        return !name.isEmpty() && !name.equals(descriptionKey(key));
    }

    public static String typeName(EntityType<?> type, ResourceLocation key) {
        String name = type.m_20676_().getString();
        if (!name.isEmpty() && !name.equals(descriptionKey(key))) {
            return name;
        }
        return humanize(key.m_135815_());
    }

    public static String entityName(Entity entity, ResourceLocation typeKey) {
        String name = entity.m_5446_().getString();
        if (typeKey != null && (name.isEmpty() || name.equals(descriptionKey(typeKey)))) {
            return humanize(typeKey.m_135815_());
        }
        return name;
    }

    private static String humanize(String path) {
        String[] parts = path.split("_");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
                builder.append(part.substring(1));
            }
        }
        return builder.length() == 0 ? path : builder.toString();
    }
}
