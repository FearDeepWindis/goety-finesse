package com.goetyfocusrevert.grimoire;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Full server-side state sent to the opening client screen.
 */
public final class GrimoireSnapshot {

    public final int kindId;
    public final boolean sneaking;
    public final List<GrimoireEntry> types;
    public final List<GrimoireEntry> entities;
    public final List<GrimoireEntry> nearby;

    public GrimoireSnapshot(int kindId, boolean sneaking, List<GrimoireEntry> types,
                            List<GrimoireEntry> entities, List<GrimoireEntry> nearby) {
        this.kindId = kindId;
        this.sneaking = sneaking;
        this.types = types;
        this.entities = entities;
        this.nearby = nearby;
    }

    public static void encode(GrimoireSnapshot msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.kindId);
        buf.writeBoolean(msg.sneaking);
        writeList(buf, msg.types);
        writeList(buf, msg.entities);
        writeList(buf, msg.nearby);
    }

    public static GrimoireSnapshot decode(FriendlyByteBuf buf) {
        int kindId = buf.readInt();
        boolean sneaking = buf.readBoolean();
        return new GrimoireSnapshot(kindId, sneaking, readList(buf), readList(buf), readList(buf));
    }

    private static void writeList(FriendlyByteBuf buf, List<GrimoireEntry> list) {
        buf.writeInt(list.size());
        for (GrimoireEntry entry : list) {
            GrimoireEntry.write(buf, entry);
        }
    }

    private static List<GrimoireEntry> readList(FriendlyByteBuf buf) {
        int size = buf.readInt();
        List<GrimoireEntry> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(GrimoireEntry.read(buf));
        }
        return list;
    }
}
