package com.goetyfocusrevert.grimoire;

import net.minecraft.network.FriendlyByteBuf;

/**
 * One displayed row: id is the UUID string (individual) or registry id (species), name is display name,
 * detail is a distance or registry id.
 */
public final class GrimoireEntry {

    public final String id;
    public final String name;
    public final String detail;

    public GrimoireEntry(String id, String name, String detail) {
        this.id = id;
        this.name = name;
        this.detail = detail;
    }

    public static void write(FriendlyByteBuf buf, GrimoireEntry entry) {
        buf.m_130070_(entry.id);
        buf.m_130070_(entry.name);
        buf.m_130070_(entry.detail);
    }

    public static GrimoireEntry read(FriendlyByteBuf buf) {
        return new GrimoireEntry(buf.m_130277_(), buf.m_130277_(), buf.m_130277_());
    }
}
