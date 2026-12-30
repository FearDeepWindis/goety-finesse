package com.goetyfocusrevert.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Common config for Goety Finesse.
 *
 * Existing keys are kept in place; new grouping sections are appended below them.
 * Every "restoreVanilla" toggle defaults to the mod's current behaviour unless the
 * option explicitly says otherwise, and turning it to vanilla restores Goety's
 * original behaviour for that feature.
 */
public final class GoetyFocusRevertConfig {

    public static final ForgeConfigSpec SPEC;

    // alerts
    public static final ForgeConfigSpec.BooleanValue ALERTS_ENABLE_HUNT_WARNING;
    public static final ForgeConfigSpec.BooleanValue ALERTS_ENABLE_WIGHT_HINT;
    public static final ForgeConfigSpec.IntValue HUNT_WARNING_TICKS;
    public static final ForgeConfigSpec.IntValue WIGHT_HINT_TICKS;

    // focusRevert
    public static final ForgeConfigSpec.BooleanValue FOCUS_RESTORE_VANILLA;

    // tesseract
    public static final ForgeConfigSpec.IntValue TESSERACT_ENCHANTABILITY;

    // pendant
    public static final ForgeConfigSpec.BooleanValue PENDANT_ENABLED;
    public static final ForgeConfigSpec.BooleanValue PENDANT_REVIVE_ENABLED;
    public static final ForgeConfigSpec.IntValue PENDANT_REVIVE_SOUL_CONSUME_PERCENT;
    public static final ForgeConfigSpec.BooleanValue PENDANT_LICH_EXTRA_HEAL_ENABLED;
    public static final ForgeConfigSpec.IntValue PENDANT_SOUL_CAPACITY;
    public static final ForgeConfigSpec.IntValue PENDANT_FEED_SOUL_COST;
    public static final ForgeConfigSpec.IntValue PENDANT_FEED_HUNGER;
    public static final ForgeConfigSpec.DoubleValue PENDANT_FEED_SATURATION;
    public static final ForgeConfigSpec.IntValue PENDANT_REVIVE_THRESHOLD_PERCENT;
    public static final ForgeConfigSpec.IntValue PENDANT_REVIVE_HEAL_PERCENT;
    public static final ForgeConfigSpec.IntValue PENDANT_REVIVE_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.IntValue PENDANT_REVIVE_INVULNERABILITY_TICKS;
    public static final ForgeConfigSpec.IntValue PENDANT_LICH_EXTRA_HEAL_SOUL_COST;

    // voodoo
    public static final ForgeConfigSpec.BooleanValue VOODOO_SHOW_HUD;
    public static final ForgeConfigSpec.IntValue VOODOO_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.IntValue VOODOO_INVULNERABILITY_TICKS;
    public static final ForgeConfigSpec.DoubleValue VOODOO_SWAP_HEAL_AMOUNT;

    // arca
    public static final ForgeConfigSpec.BooleanValue ARCA_ENABLE_COMPASS_REVIVE;
    public static final ForgeConfigSpec.BooleanValue ARCA_ENABLE_RETURN_TO_LAST_PULL;
    public static final ForgeConfigSpec.IntValue ARCA_COMPASS_REVIVE_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.IntValue ARCA_RETURN_COOLDOWN_TICKS;

    // soulCandle
    public static final ForgeConfigSpec.BooleanValue SOUL_CANDLE_ENABLE_GROWTH;

    // rituals
    public static final ForgeConfigSpec.BooleanValue RITUAL_END_IN_END_NO_STRUCTURE;
    public static final ForgeConfigSpec.BooleanValue RITUAL_END_OUTSIDE_END;
    public static final ForgeConfigSpec.BooleanValue RITUAL_ADEPT_IN_NETHER_NO_STRUCTURE;
    public static final ForgeConfigSpec.BooleanValue RITUAL_ADEPT_OUTSIDE_NETHER;
    public static final ForgeConfigSpec.BooleanValue RITUAL_EXPERT_REQUIRES_ADEPT;
    public static final ForgeConfigSpec.BooleanValue RITUAL_EXPERT_IN_FORTRESS;
    public static final ForgeConfigSpec.BooleanValue RITUAL_EXPERT_OUTSIDE_NETHER;

    // grimoire
    public static final ForgeConfigSpec.BooleanValue GRIMOIRE_ENABLE_SCREEN;

    // necromancer
    public static final ForgeConfigSpec.BooleanValue NECROMANCER_RESTORE_VANILLA_RANGE;

    // blackBeast
    public static final ForgeConfigSpec.BooleanValue BLACK_BEAST_RESTORE_VANILLA;
    public static final ForgeConfigSpec.IntValue BLACK_BEAST_FIRST_STRENGTH_DAY;
    public static final ForgeConfigSpec.IntValue BLACK_BEAST_SECOND_STRENGTH_DAY;

    // drownedNecromancer
    public static final ForgeConfigSpec.BooleanValue DROWNED_NECROMANCER_RESTORE_VANILLA;
    public static final ForgeConfigSpec.IntValue DROWNED_STEAM_ROUND_INTERVAL_TICKS;

    // warlock
    public static final ForgeConfigSpec.BooleanValue WARLOCK_RESTORE_VANILLA;

    // whisperer
    public static final ForgeConfigSpec.BooleanValue WHISPERER_WILD_ROBE_EXTRA_SPELL;
    public static final ForgeConfigSpec.BooleanValue WHISPERER_FOCUS_ENCHANTMENTS;
    public static final ForgeConfigSpec.BooleanValue WHISPERER_REMOVE_EMPTY_CAST;
    public static final ForgeConfigSpec.BooleanValue ENDERLING_BLASTLING_KITE;
    public static final ForgeConfigSpec.BooleanValue ENDERLING_SNARELING_BIND_BOSS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("alerts");
        ALERTS_ENABLE_HUNT_WARNING = builder
                .comment("Enable the illager hunt early-warning countdown HUD (only shown to the triggering player wearing the Alarming Charm).",
                        "When disabled, hunts spawn immediately with Goety's original sounds, glow and Bad Omen.")
                .define("enableHuntWarning", true);
        ALERTS_ENABLE_WIGHT_HINT = builder
                .comment("Enable the nearby wight spawn location HUD for the triggering player wearing the Alarming Charm.",
                        "When disabled, wights spawn with Goety's original behaviour only.")
                .define("enableWightHint", true);
        HUNT_WARNING_TICKS = builder
                .comment("How many ticks of advance warning an illager hunt gives to the triggering player wearing the Alarming Charm.",
                        "1200 ticks = 60 seconds. Set to 0 to disable the early warning (hunts spawn immediately like vanilla Goety).")
                .defineInRange("huntWarningTicks", 1200, 0, 48000);
        WIGHT_HINT_TICKS = builder
                .comment("How many ticks the wight spawn location hint stays above the hotbar.",
                        "200 ticks = 10 seconds. Set to 0 to disable the hint.")
                .defineInRange("wightHintTicks", 200, 0, 24000);
        builder.pop();

        builder.push("focusRevert");
        FOCUS_RESTORE_VANILLA = builder
                .comment("Restore Goety's original spell-focus reservation system (2.5.61+).",
                        "Default false keeps this mod's 2.5.60-style wand-internal focus behaviour.",
                        "Set true to go back to Goety's original behaviour.")
                .define("restoreVanilla", false);
        builder.pop();

        builder.push("tesseract");
        TESSERACT_ENCHANTABILITY = builder
                .comment("Enchantment value of the Esoteric Tesseract; above 0 lets it be enchanted at an enchanting table.",
                        "Default 15 gives normal enchanting-table offers for the four tesseract enchantments (and vanilla Unbreaking).")
                .defineInRange("tesseractEnchantability", 15, 0, 100);
        builder.pop();

        builder.push("pendant");
        PENDANT_ENABLED = builder
                .comment("Master switch for this mod's Pendant of Hunger changes.",
                        "Default true keeps all improvements. Set false to restore Goety's original pendant behaviour completely.")
                .define("enabled", true);
        PENDANT_REVIVE_ENABLED = builder
                .comment("Whether the Pendant of Hunger can revive the wearer on lethal damage.")
                .define("reviveEnabled", true);
        PENDANT_REVIVE_SOUL_CONSUME_PERCENT = builder
                .comment("Percentage of currently stored pendant soul energy consumed by each revive.",
                        "Default 100 empties the pendant as before; 0 keeps all soul energy.")
                .defineInRange("reviveSoulConsumePercent", 100, 0, 100);
        PENDANT_LICH_EXTRA_HEAL_ENABLED = builder
                .comment("Whether liches can spend pendant soul energy to repeat Goety's lich soul-heal (requires lichExtraHealSoulCost > 0).")
                .define("lichExtraHealEnabled", true);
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
        VOODOO_SHOW_HUD = builder
                .comment("Show the held Taglock Kit's bound-target position HUD above the hotbar.")
                .define("showHud", true);
        VOODOO_COOLDOWN_TICKS = builder
                .comment("Cooldown in ticks applied to all Taglock Kits (voodoo dolls) after a lethal-damage servant swap.",
                        "1200 ticks = 60 seconds. Set to 0 to disable the cooldown.")
                .defineInRange("swapCooldownTicks", 1200, 0, 72000);
        VOODOO_INVULNERABILITY_TICKS = builder
                .comment("Ticks of vanilla login-style invulnerability granted by the lethal-damage servant swap.",
                        "20 ticks = 1 second, using the same ServerPlayer protection as re-joining the game.")
                .defineInRange("swapInvulnerabilityTicks", 20, 0, 1200);
        VOODOO_SWAP_HEAL_AMOUNT = builder
                .comment("Minimum health (health points; 2 points = 1 heart) restored after a voodoo swap.",
                        "Default 1.0 keeps current behaviour (lethal damage leaves exactly 1 health point).")
                .defineInRange("swapHealAmount", 1.0, 0.0, 1024.0);
        builder.pop();

        builder.push("arca");
        ARCA_ENABLE_COMPASS_REVIVE = builder
                .comment("Allow the Arca Compass's own selected point to be used for revival.",
                        "When disabled (or when no safe point exists), revival falls back to the original Soul Arca.")
                .define("enableCompassRevive", true);
        ARCA_ENABLE_RETURN_TO_LAST_PULL = builder
                .comment("Allow right-clicking your own Soul Arca with the Arca Compass to return to the position you were last pulled from.")
                .define("enableReturnToLastPull", true);
        ARCA_COMPASS_REVIVE_COOLDOWN_TICKS = builder
                .comment("Cooldown in ticks after reviving at the Arca Compass's selected point. 0 = no cooldown.")
                .defineInRange("compassReviveCooldownTicks", 0, 0, 72000);
        ARCA_RETURN_COOLDOWN_TICKS = builder
                .comment("Cooldown in ticks after returning to the last Soul Arca pull position. 0 = no cooldown.")
                .defineInRange("returnCooldownTicks", 0, 0, 72000);
        builder.pop();

        builder.push("soulCandle");
        SOUL_CANDLE_ENABLE_GROWTH = builder
                .comment("Enable this mod's Soul Candlestick growth (1.5x per 5s active supply, capped at 16).",
                        "Default true keeps this mod's growth feature enabled; set false to restore Goety's",
                        "original constant 1 soul/tick candle behaviour.")
                .define("enableGrowth", true);
        builder.pop();

        builder.push("rituals");
        RITUAL_END_IN_END_NO_STRUCTURE = builder
                .comment("End Ritual can be performed directly in the End dimension (or any biome tagged as End) without the end structure.")
                .define("endRitualInEndNoStructure", true);
        RITUAL_END_OUTSIDE_END = builder
                .comment("End Ritual can also be performed outside the End when its structure requirements are met.")
                .define("endRitualOutsideEnd", true);
        RITUAL_ADEPT_IN_NETHER_NO_STRUCTURE = builder
                .comment("Adept Nether Ritual can be performed directly in the Nether without the adept_nether structure.")
                .define("adeptNetherInNetherNoStructure", true);
        RITUAL_ADEPT_OUTSIDE_NETHER = builder
                .comment("Adept Nether Ritual can also be performed outside the Nether when its structure requirements are met.")
                .define("adeptNetherOutsideNether", true);
        RITUAL_EXPERT_REQUIRES_ADEPT = builder
                .comment("Expert Nether Ritual requires the Adept Nether Ritual site requirement as a prerequisite.",
                        "Set false to skip the adept_nether prerequisite check.")
                .define("expertNetherRequiresAdept", true);
        RITUAL_EXPERT_IN_FORTRESS = builder
                .comment("Expert Nether Ritual can be performed directly inside a Nether Fortress.")
                .define("expertNetherInFortress", true);
        RITUAL_EXPERT_OUTSIDE_NETHER = builder
                .comment("Expert Nether Ritual can also be performed outside the Nether when its structure requirements are met.")
                .define("expertNetherOutsideNether", true);
        builder.pop();

        builder.push("grimoire");
        GRIMOIRE_ENABLE_SCREEN = builder
                .comment("Right-clicking air with a Goodwill/Grudge/Grounding Grimoire opens this mod's management screen.",
                        "Default false; the management screen is opened with the grimoire key (default X) instead.",
                        "Right-clicking a living entity always uses Goety's original add/remove interaction.")
                .define("enableScreen", false);
        builder.pop();

        builder.push("necromancer");
        NECROMANCER_RESTORE_VANILLA_RANGE = builder
                .comment("Use Goety's original 12-block summon range gate for Necromancer summon spells.",
                        "Default false keeps this mod's feature (no 12-block summon distance limit).",
                        "Set true to restore Goety's original 12-block range gate. The walk-closer goal",
                        "already matches Goety's original behaviour and is not changed by this option.")
                .define("restoreVanillaSummonRange", false);
        builder.pop();

        builder.push("blackBeast");
        BLACK_BEAST_RESTORE_VANILLA = builder
                .comment("Use Goety's original Black Beast day-strength behaviour (50/100 days and suppressed in clear sunlight).",
                        "Default false keeps this mod's feature (custom day thresholds below and no sunlight suppression).",
                        "Set true to restore Goety's original 50/100-day thresholds and clear-sunlight suppression;",
                        "firstStrengthDay/secondStrengthDay then have no effect.")
                .define("restoreVanilla", false);
        BLACK_BEAST_FIRST_STRENGTH_DAY = builder
                .comment("In-game days before a Black Beast gains the first tier of its day buffs (only when restoreVanilla is false).",
                        "Default 15 days. Uses Goety's blackBeastDayTimeBase setting (life age, or world day time).",
                        "When restoreVanilla is false the sunlight restriction is removed.")
                .defineInRange("firstStrengthDay", 15, 0, 50000);
        BLACK_BEAST_SECOND_STRENGTH_DAY = builder
                .comment("In-game days before a Black Beast gains the second (stronger) tier of its day buffs (only when restoreVanilla is false).",
                        "Default 30 days. Uses Goety's blackBeastDayTimeBase setting (life age, or world day time).")
                .defineInRange("secondStrengthDay", 30, 0, 50000);
        builder.pop();

        builder.push("drownedNecromancer");
        DROWNED_NECROMANCER_RESTORE_VANILLA = builder
                .comment("Restore Goety's original Drowned Necromancer cast timings.",
                        "Default false keeps this mod's fixes (Trident Storm lock aligned to animation, summon ends on cast tick, faster Steam Rapid Fire rounds).",
                        "Set true to use original Goety behaviour.")
                .define("restoreVanilla", false);
        DROWNED_STEAM_ROUND_INTERVAL_TICKS = builder
                .comment("Ticks between each 5-shot volley of the Drowned Necromancer's Steam Rapid Fire (only when restoreVanilla is false).",
                        "Goety default is 18 ticks; the five shots themselves take 10 ticks, so 12 leaves a 2-tick gap.",
                        "Range 2..18; values below 10 make the next volley start before the previous five shots finish.")
                .defineInRange("steamRoundIntervalTicks", 12, 2, 18);
        builder.pop();

        builder.push("warlock");
        WARLOCK_RESTORE_VANILLA = builder
                .comment("Restore Goety's original Warlock AI (allies are re-buffed with Berserk Fungus even if they already have all three effects).",
                        "Default false keeps this mod's fix that skips redundant buffs.")
                .define("restoreVanilla", false);
        builder.pop();

        builder.push("whisperer");
        WHISPERER_WILD_ROBE_EXTRA_SPELL = builder
                .comment("Whisperer/Wavewhisperer summoned while wearing Wild Robes cast an additional random spell",
                        "(one of the remaining two, not the same as the primary) together with the primary spell.",
                        "The flag is fixed at summon time like Upgraded: removing the robe later does not disable it.")
                .define("wildRobeExtraSpell", true);
        WHISPERER_FOCUS_ENCHANTMENTS = builder
                .comment("Whisperer/Wavewhisperer inherit Potency and Duration from their Whispering Focus",
                        "and pass them to their summoned vines with Overgrowth/Entangling-like rules.",
                        "Quick Growing Vine: Duration adds seconds. Poison Quill Vine: Duration uses 7*(duration+1)",
                        "and Potency applies BUFF. Entangle Vines: Duration extends lifespan, damage is unchanged.")
                .define("focusEnchantments", true);
        WHISPERER_REMOVE_EMPTY_CAST = builder
                .comment("Remove the empty cast from Whisperer's spell roll and normalize the three real spells",
                        "(original weights 55%/12.5%/20% -> 384/89/139 out of 612).",
                        "Set false to keep Goety's original roll including the 12.5% empty cast.")
                .define("removeEmptyCast", true);
        builder.pop();

        builder.push("enderling");
        ENDERLING_BLASTLING_KITE = builder
                .comment("Blastlings keep firing while retreating from close enemies instead of stopping when the target gets close.",
                        "Also prevents the hide-and-teleport step from interrupting the retreat.",
                        "Applies to hostile and summoned Blastlings. Set false to use Goety's original AI.")
                .define("blastlingKite", true);
        ENDERLING_SNARELING_BIND_BOSS = builder
                .comment("When a Snareling's goop hits a boss/untangleable creature it cannot tangle, that Snareling binds it.",
                        "The bound boss is rooted like Tangled without a status effect, is forced to target the binding Snareling,",
                        "and only the bound boss can damage that Snareling until one of them dies.",
                        "Applies to hostile and summoned Snarelings. Set false to use Goety's original AI.")
                .define("snarelingBindBoss", true);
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
