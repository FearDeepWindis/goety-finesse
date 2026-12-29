package com.goetyfocusrevert.network;

import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.grimoire.GrimoireSnapshot;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * 自建一条通道，不碰 Goety 的 ModNetwork.INSTANCE（那个通道里已经注册了十几个包，序号不可控）。
 */
public final class ModNetwork {

    private static final String PROTOCOL = "1";

    @SuppressWarnings("deprecation")
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(GoetyFocusRevert.MODID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals);

    private ModNetwork() {
    }

    public static void init() {
        CHANNEL.messageBuilder(C2SOpenWandBag.class, 0)
                .encoder(C2SOpenWandBag::encode)
                .decoder(C2SOpenWandBag::decode)
                .consumerMainThread((msg, ctx) -> C2SOpenWandBag.handle(ctx.get().getSender()))
                .add();
        CHANNEL.messageBuilder(S2CHuntWarning.class, 1)
                .encoder(S2CHuntWarning::encode)
                .decoder(S2CHuntWarning::decode)
                .consumerMainThread((msg, ctx) -> S2CHuntWarning.handle(msg))
                .add();
        CHANNEL.messageBuilder(S2CWightHint.class, 2)
                .encoder(S2CWightHint::encode)
                .decoder(S2CWightHint::decode)
                .consumerMainThread((msg, ctx) -> S2CWightHint.handle(msg))
                .add();
        CHANNEL.messageBuilder(S2CVoodooTarget.class, 3)
                .encoder(S2CVoodooTarget::encode)
                .decoder(S2CVoodooTarget::decode)
                .consumerMainThread((msg, ctx) -> S2CVoodooTarget.handle(msg))
                .add();
        CHANNEL.messageBuilder(C2SGrimoireAction.class, 4)
                .encoder(C2SGrimoireAction::encode)
                .decoder(C2SGrimoireAction::decode)
                .consumerMainThread((msg, ctx) -> C2SGrimoireAction.handle(ctx.get().getSender(), msg))
                .add();
        CHANNEL.messageBuilder(S2CGrimoireData.class, 5)
                .encoder(S2CGrimoireData::encode)
                .decoder(S2CGrimoireData::decode)
                .consumerMainThread((msg, ctx) -> S2CGrimoireData.handle(msg))
                .add();
        CHANNEL.messageBuilder(C2SOpenGrimoire.class, 6)
                .encoder(C2SOpenGrimoire::encode)
                .decoder(C2SOpenGrimoire::decode)
                .consumerMainThread((msg, ctx) -> C2SOpenGrimoire.handle(ctx.get().getSender(), msg))
                .add();
    }

    /** Sends our hunt countdown packet through OUR channel (never Goety's channel). */
    public static void sendHuntWarning(ServerPlayer player, int remainingTicks) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new S2CHuntWarning(remainingTicks));
    }

    /** Sends our wight location hint packet through OUR channel (never Goety's channel). */
    public static void sendWightHint(ServerPlayer player, double x, double y, double z, int durationTicks) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new S2CWightHint(x, y, z, durationTicks));
    }

    /** Sends the held Taglock Kit target's name/position to the client HUD. */
    public static void sendVoodooTarget(ServerPlayer player, String name, boolean hasPosition,
                                        double x, double y, double z, boolean sameDimension, String dimension) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new S2CVoodooTarget(name, hasPosition, x, y, z, sameDimension, dimension));
    }

    /** Sends grimoire state to the client screen. */
    public static void sendGrimoireData(ServerPlayer player, GrimoireSnapshot snapshot) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new S2CGrimoireData(snapshot));
    }
}
