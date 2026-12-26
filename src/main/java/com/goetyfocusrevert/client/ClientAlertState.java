package com.goetyfocusrevert.client;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Client-side countdown and wight hint list, fed by S2CHuntWarning / S2CWightHint.
 */
public final class ClientAlertState {

    private static int huntRemainingTicks;
    private static final List<WightHint> WIGHT_HINTS = new ArrayList<>();
    private static long lastGameTime = Long.MIN_VALUE;
    public static final int VOODOO_HUD_TTL_TICKS = 20;
    private static String voodooName = "";
    private static boolean voodooHasPosition;
    private static double voodooX;
    private static double voodooY;
    private static double voodooZ;
    private static boolean voodooSameDimension;
    private static String voodooDimension = "";
    private static int voodooRemainingTicks;

    private ClientAlertState() {
    }

    public static int getHuntRemainingTicks() {
        return huntRemainingTicks;
    }

    public static void setHuntRemaining(int ticks) {
        huntRemainingTicks = Math.max(0, ticks);
    }

    public static void addWightHint(double x, double y, double z, int durationTicks) {
        if (durationTicks <= 0) {
            return;
        }
        WIGHT_HINTS.add(new WightHint(x, y, z, durationTicks));
        while (WIGHT_HINTS.size() > 8) {
            WIGHT_HINTS.remove(0);
        }
    }

    public static List<WightHint> getWightHints() {
        return WIGHT_HINTS;
    }

    public static void setVoodooTarget(String name, boolean hasPosition, double x, double y, double z,
                                       boolean sameDimension, String dimension) {
        voodooName = name == null ? "" : name;
        voodooHasPosition = hasPosition;
        voodooX = x;
        voodooY = y;
        voodooZ = z;
        voodooSameDimension = sameDimension;
        voodooDimension = dimension == null ? "" : dimension;
        voodooRemainingTicks = VOODOO_HUD_TTL_TICKS;
    }

    public static int getVoodooRemainingTicks() {
        return voodooRemainingTicks;
    }

    public static String getVoodooName() {
        return voodooName;
    }

    public static boolean hasVoodooPosition() {
        return voodooHasPosition;
    }

    public static double getVoodooX() {
        return voodooX;
    }

    public static double getVoodooY() {
        return voodooY;
    }

    public static double getVoodooZ() {
        return voodooZ;
    }

    public static boolean isVoodooSameDimension() {
        return voodooSameDimension;
    }

    public static String getVoodooDimension() {
        return voodooDimension;
    }

    public static void tick(long gameTime) {
        if (lastGameTime == Long.MIN_VALUE) {
            lastGameTime = gameTime;
        }
        long elapsed = Math.max(0L, Math.min(20L, gameTime - lastGameTime));
        lastGameTime = gameTime;
        if (huntRemainingTicks > 0) {
            huntRemainingTicks = (int) Math.max(0L, huntRemainingTicks - elapsed);
        }
        if (voodooRemainingTicks > 0) {
            voodooRemainingTicks = (int) Math.max(0L, voodooRemainingTicks - elapsed);
        }
        Iterator<WightHint> iterator = WIGHT_HINTS.iterator();
        while (iterator.hasNext()) {
            WightHint hint = iterator.next();
            hint.remainingTicks = (int) Math.max(0L, hint.remainingTicks - elapsed);
            if (hint.remainingTicks <= 0) {
                iterator.remove();
            }
        }
    }

    public static void clear() {
        huntRemainingTicks = 0;
        WIGHT_HINTS.clear();
        lastGameTime = Long.MIN_VALUE;
        voodooName = "";
        voodooHasPosition = false;
        voodooX = 0.0D;
        voodooY = 0.0D;
        voodooZ = 0.0D;
        voodooSameDimension = false;
        voodooDimension = "";
        voodooRemainingTicks = 0;
    }

    public static final class WightHint {
        public final double x;
        public final double y;
        public final double z;
        public int remainingTicks;

        WightHint(double x, double y, double z, int remainingTicks) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.remainingTicks = remainingTicks;
        }
    }
}
