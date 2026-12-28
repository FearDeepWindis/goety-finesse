package com.goetyfocusrevert.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Common config for the hunt early-warning and wight hint HUD.
 */
public final class GoetyFocusRevertConfig {

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue HUNT_WARNING_TICKS;
    public static final ForgeConfigSpec.IntValue WIGHT_HINT_TICKS;
    public static final ForgeConfigSpec.IntValue TESSERACT_ENCHANTABILITY;
    public static final ForgeConfigSpec.IntValue PENDANT_SOUL_CAPACITY;
    public static final ForgeConfigSpec.IntValue PENDANT_FEED_SOUL_COST;
    public static final ForgeConfigSpec.IntValue PENDANT_FEED_HUNGER;
    public static final ForgeConfigSpec.DoubleValue PENDANT_FEED_SATURATION;
    public static final ForgeConfigSpec.IntValue PENDANT_REVIVE_THRESHOLD_PERCENT;
    public static final ForgeConfigSpec.IntValue PENDANT_REVIVE_HEAL_PERCENT;
    public static final ForgeConfigSpec.IntValue PENDANT_REVIVE_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.IntValue PENDANT_REVIVE_INVULNERABILITY_TICKS;
    public static final ForgeConfigSpec.IntValue PENDANT_LICH_EXTRA_HEAL_SOUL_COST;
    public static final ForgeConfigSpec.IntValue VOODOO_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.IntValue VOODOO_INVULNERABILITY_TICKS;
    public static final ForgeConfigSpec.IntValue BLACK_BEAST_FIRST_STRENGTH_DAY;
    public static final ForgeConfigSpec.IntValue BLACK_BEAST_SECOND_STRENGTH_DAY;
    public static final ForgeConfigSpec.IntValue DROWNED_STEAM_ROUND_INTERVAL_TICKS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("alerts");
        HUNT_WARNING_TICKS = builder
                .comment("How many ticks of advance warning an illager hunt gives to the triggering player wearing the Alarming Charm.",
                        "1200 ticks = 60 seconds. Set to 0 to disable the early warning (hunts spawn immediately like vanilla Goety).")
                .defineInRange("huntWarningTicks", 1200, 0, 48000);
        WIGHT_HINT_TICKS = builder
                .comment("How many ticks the wight spawn location hint stays above the hotbar.",
                        "200 ticks = 10 seconds. Set to 0 to disable the hint.")
                .defineInRange("wightHintTicks", 200, 0, 24000);
        builder.pop();
        builder.push("tesseract");
        TESSERACT_ENCHANTABILITY = builder
                .comment("Enchantment value of the Esoteric Tesseract; above 0 lets it be enchanted at an enchanting table.",
                        "Default 15 gives normal enchanting-table offers for the four tesseract enchantments (and vanilla Unbreaking).")
                .defineInRange("tesseractEnchantability", 15, 0, 100);
        builder.pop();
        builder.push("pendant");
        PENDANT_SOUL_CAPACITY = builder
                .comment("Maximum soul energy the Pendant of Hunger can store.")
                .defineInRange("soulCapacity", 10000, 1, 1000000);
        PENDANT_FEED_SOUL_COST = builder
                .comment("Soul energy consumed each time the pendant feeds the wearer.")
                .defineInRange("feedSoulCost", 100, 1, 1000000);
        PENDANT_FEED_HUNGER = builder
                .comment("Hunger points restored per feeding (2 points = 1 hunger shank).")
                .defineInRange("feedHungerPoints", 2, 0, 40);
        PENDANT_FEED_SATURATION = builder
                .comment("Saturation points restored per feeding (3 points = 3 saturation).")
                .defineInRange("feedSaturationPoints", 3.0, 0.0, 40.0);
        PENDANT_REVIVE_THRESHOLD_PERCENT = builder
                .comment("The lethal-damage revive triggers only when stored soul energy is strictly greater than this percentage of capacity.")
                .defineInRange("reviveThresholdPercent", 80, 0, 100);
        PENDANT_REVIVE_HEAL_PERCENT = builder
                .comment("Percentage of max health restored by the lethal-damage revive.")
                .defineInRange("reviveHealPercent", 30, 1, 100);
        PENDANT_REVIVE_COOLDOWN_TICKS = builder
                .comment("Cooldown in ticks after the lethal-damage revive (3600 ticks = 180 seconds).",
                        "During the cooldown all pendant effects are disabled: no feeding, no soul storage,",
                        "no eating at full hunger, no revive and no lich extra heal.")
                .defineInRange("reviveCooldownTicks", 3600, 0, 72000);
        PENDANT_REVIVE_INVULNERABILITY_TICKS = builder
                .comment("Ticks of vanilla login-style invulnerability granted by the lethal-damage revive.",
                        "100 ticks = 5 seconds, using the same ServerPlayer protection as re-joining the game.")
                .defineInRange("reviveInvulnerabilityTicks", 100, 0, 1200);
        PENDANT_LICH_EXTRA_HEAL_SOUL_COST = builder
                .comment("Soul energy spent from the pendant to repeat Goety's lich soul-heal once every time it heals.",
                        "Default 50; set to 0 to disable the extra heal.")
                .defineInRange("lichExtraHealSoulCost", 50, 0, 1000000);
        builder.pop();
        builder.push("voodoo");
        VOODOO_COOLDOWN_TICKS = builder
                .comment("Cooldown in ticks applied to all Taglock Kits (voodoo dolls) after a lethal-damage servant swap.",
                        "1200 ticks = 60 seconds. Set to 0 to disable the cooldown.")
                .defineInRange("swapCooldownTicks", 1200, 0, 72000);
        VOODOO_INVULNERABILITY_TICKS = builder
                .comment("Ticks of vanilla login-style invulnerability granted by the lethal-damage servant swap.",
                        "20 ticks = 1 second, using the same ServerPlayer protection as re-joining the game.")
                .defineInRange("swapInvulnerabilityTicks", 20, 0, 1200);
        builder.pop();
        builder.push("blackBeast");
        BLACK_BEAST_FIRST_STRENGTH_DAY = builder
                .comment("In-game days before a Black Beast gains the first tier of its day buffs.",
                        "Default 15 days. Uses Goety's blackBeastDayTimeBase setting (life age, or world day time).",
                        "During sunlight the buff now no longer requires shade/rain (the sunlight restriction is removed).")
                .defineInRange("firstStrengthDay", 15, 0, 50000);
        BLACK_BEAST_SECOND_STRENGTH_DAY = builder
                .comment("In-game days before a Black Beast gains the second (stronger) tier of its day buffs.",
                        "Default 30 days. Uses Goety's blackBeastDayTimeBase setting (life age, or world day time).")
                .defineInRange("secondStrengthDay", 30, 0, 50000);
        builder.pop();
        builder.push("drownedNecromancer");
        DROWNED_STEAM_ROUND_INTERVAL_TICKS = builder
                .comment("Ticks between each 5-shot volley of the Drowned Necromancer's Steam Rapid Fire.",
                        "Goety default is 18 ticks; the five shots themselves take 10 ticks, so 12 leaves a 2-tick gap.",
                        "Range 2..18; values below 10 make the next volley start before the previous five shots finish.")
                .defineInRange("steamRoundIntervalTicks", 12, 2, 18);
        builder.pop();
        SPEC = builder.build();
    }

    /**
     * Converts a configured day value to ticks, clamped to the int range.
     */
    public static int blackBeastDayTicks(int days) {
        int clamped = Math.max(0, days);
        long ticks = (long) clamped * 24000L;
        return (int) Math.min(Integer.MAX_VALUE, ticks);
    }

    private GoetyFocusRevertConfig() {
    }
}
