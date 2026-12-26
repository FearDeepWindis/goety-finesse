package com.goetyfocusrevert.network;

import com.goetyfocusrevert.client.ClientAlertState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/**
 * Tells the client where a naturally spawned wight appeared and for how long to show the hint.
 */
public final class S2CWightHint {

    private final double x;
    private final double y;
    private final double z;
    private final int durationTicks;

    public S2CWightHint(double x, double y, double z, int durationTicks) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.durationTicks = durationTicks;
    }

    public static void encode(S2CWightHint msg, FriendlyByteBuf buf) {
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
        buf.writeInt(msg.durationTicks);
    }

    public static S2CWightHint decode(FriendlyByteBuf buf) {
        return new S2CWightHint(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readInt());
    }

    public static void handle(S2CWightHint msg) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientAlertState.addWightHint(msg.x, msg.y, msg.z, msg.durationTicks));
    }
}
