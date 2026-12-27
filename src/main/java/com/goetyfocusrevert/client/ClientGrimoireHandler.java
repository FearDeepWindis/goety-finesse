package com.goetyfocusrevert.client;

import com.goetyfocusrevert.grimoire.GrimoireSnapshot;
import net.minecraft.client.Minecraft;

public final class ClientGrimoireHandler {

    private ClientGrimoireHandler() {
    }

    public static void open(GrimoireSnapshot snapshot) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91080_ instanceof GrimoireScreen screen && screen.matchesKind(snapshot.kindId)) {
            screen.applySnapshot(snapshot);
        } else {
            mc.m_91152_(new GrimoireScreen(snapshot));
        }
    }
}
