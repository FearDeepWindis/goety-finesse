package com.goetyfocusrevert.network;

import com.goetyfocusrevert.client.ClientAlertState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/**
 * Updates the client-side HUD with the held Taglock Kit's bound target name/position.
 */
public final class S2CVoodooTarget {

    private final String name;
    private final boolean hasPosition;
    private final double x;
    private final double y;
    private final double z;
    private final boolean sameDimension;
    private final String dimension;

    public S2CVoodooTarget(String name, boolean hasPosition, double x, double y, double z,
                           boolean sameDimension, String dimension) {
        this.name = name;
        this.hasPosition = hasPosition;
        this.x = x;
        this.y = y;
        this.z = z;
        this.sameDimension = sameDimension;
        this.dimension = dimension;
    }

    public static void encode(S2CVoodooTarget msg, FriendlyByteBuf buf) {
        buf.m_130070_(msg.name);
        buf.writeBoolean(msg.hasPosition);
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
        buf.writeBoolean(msg.sameDimension);
        buf.m_130070_(msg.dimension);
    }

    public static S2CVoodooTarget decode(FriendlyByteBuf buf) {
        return new S2CVoodooTarget(buf.m_130277_(), buf.readBoolean(),
                buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readBoolean(), buf.m_130277_());
    }

    public static void handle(S2CVoodooTarget msg) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientAlertState.setVoodooTarget(
                msg.name, msg.hasPosition, msg.x, msg.y, msg.z, msg.sameDimension, msg.dimension));
    }
}
