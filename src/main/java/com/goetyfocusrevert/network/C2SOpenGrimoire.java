package com.goetyfocusrevert.network;

import com.goetyfocusrevert.grimoire.GrimoireServer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

/** Client asks the server to open the management screen for the grimoire held in either hand. */
public final class C2SOpenGrimoire {

    public C2SOpenGrimoire() {
    }

    public static void encode(C2SOpenGrimoire msg, FriendlyByteBuf buf) {
    }

    public static C2SOpenGrimoire decode(FriendlyByteBuf buf) {
        return new C2SOpenGrimoire();
    }

    public static void handle(ServerPlayer player, C2SOpenGrimoire msg) {
        GrimoireServer.openForHeldBook(player);
    }
}
