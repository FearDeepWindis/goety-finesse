package com.goetyfocusrevert.network;

import com.goetyfocusrevert.client.ClientAlertState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/**
 * Tells the client how many ticks remain before the announced hunt arrives (0 hides the HUD).
 */
public final class S2CHuntWarning {

    private final int remainingTicks;

    public S2CHuntWarning(int remainingTicks) {
        this.remainingTicks = remainingTicks;
    }

    public static void encode(S2CHuntWarning msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.remainingTicks);
    }

    public static S2CHuntWarning decode(FriendlyByteBuf buf) {
        return new S2CHuntWarning(buf.readInt());
    }

    public static void handle(S2CHuntWarning msg) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientAlertState.setHuntRemaining(msg.remainingTicks));
    }
}
