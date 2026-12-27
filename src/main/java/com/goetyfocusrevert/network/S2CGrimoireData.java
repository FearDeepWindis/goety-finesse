package com.goetyfocusrevert.network;

import com.goetyfocusrevert.client.ClientGrimoireHandler;
import com.goetyfocusrevert.grimoire.GrimoireSnapshot;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

public final class S2CGrimoireData {

    private final GrimoireSnapshot snapshot;

    public S2CGrimoireData(GrimoireSnapshot snapshot) {
        this.snapshot = snapshot;
    }

    public static void encode(S2CGrimoireData msg, FriendlyByteBuf buf) {
        GrimoireSnapshot.encode(msg.snapshot, buf);
    }

    public static S2CGrimoireData decode(FriendlyByteBuf buf) {
        return new S2CGrimoireData(GrimoireSnapshot.decode(buf));
    }

    public static void handle(S2CGrimoireData msg) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientGrimoireHandler.open(msg.snapshot));
    }
}
