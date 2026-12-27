package com.goetyfocusrevert.network;

import com.goetyfocusrevert.grimoire.GrimoireServer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public final class C2SGrimoireAction {

    private final int kindId;
    private final int action;
    private final String value;

    public C2SGrimoireAction(int kindId, int action, String value) {
        this.kindId = kindId;
        this.action = action;
        this.value = value == null ? "" : value;
    }

    public static void encode(C2SGrimoireAction msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.kindId);
        buf.writeInt(msg.action);
        buf.m_130070_(msg.value);
    }

    public static C2SGrimoireAction decode(FriendlyByteBuf buf) {
        return new C2SGrimoireAction(buf.readInt(), buf.readInt(), buf.m_130277_());
    }

    public static void handle(ServerPlayer player, C2SGrimoireAction msg) {
        GrimoireServer.handleAction(player, msg.kindId, msg.action, msg.value);
    }
}
