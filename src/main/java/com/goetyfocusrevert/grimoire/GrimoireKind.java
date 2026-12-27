package com.goetyfocusrevert.grimoire;

import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.items.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The three Goety grimoires that get a custom management screen.
 */
public enum GrimoireKind {

    GOODWILL(0, "item.goety.grimoire_of_goodwill"),
    GRUDGE(1, "item.goety.grimoire_of_grudges"),
    GROUNDING(2, "item.goety.grimoire_of_grounding");

    private final int id;
    private final String itemLangKey;

    GrimoireKind(int id, String itemLangKey) {
        this.id = id;
        this.itemLangKey = itemLangKey;
    }

    public int id() {
        return id;
    }

    public String itemLangKey() {
        return itemLangKey;
    }

    public static GrimoireKind byId(int id) {
        for (GrimoireKind kind : values()) {
            if (kind.id == id) {
                return kind;
            }
        }
        return null;
    }

    public static GrimoireKind fromItem(Item item) {
        if (item == ModItems.GRIMOIRE_OF_GOODWILL.get()) {
            return GOODWILL;
        }
        if (item == ModItems.GRIMOIRE_OF_GRUDGES.get()) {
            return GRUDGE;
        }
        if (item == ModItems.GRIMOIRE_OF_GROUNDING.get()) {
            return GROUNDING;
        }
        return null;
    }

    public static GrimoireKind fromStack(ItemStack stack) {
        return stack == null || stack.m_41619_() ? null : fromItem(stack.m_41720_());
    }

    /** Grudge spells refuse to record armor stands, matching GrudgeGrimoire's own click behavior. */
    public static boolean isGrudgeExcludedType(EntityType<?> type) {
        return type == EntityType.f_20529_ || type == ModEntityType.HAUNTED_ARMOR_STAND.get();
    }
}
