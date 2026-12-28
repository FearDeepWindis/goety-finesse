package com.goetyfocusrevert;

import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import com.goetyfocusrevert.enchant.ModEnchantments;
import com.goetyfocusrevert.menu.ModMenuTypes;
import com.goetyfocusrevert.network.ModNetwork;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Goety Finesse — 「诡厄巫法 Goety」的体验优化补丁：
 * 魔杖/聚晶回退到 2.5.60.x 的内部槽行为、Z 键聚晶包储存界面、玩家告警 HUD，
 * 奥术方匣四枚附魔，以及灵魂能量驱动的饥饿吊坠。
 *
 * 全部行为通过 Mixin 覆写 Goety 自身的类实现，不改动 Goety 的 jar。
 */
@Mod(GoetyFocusRevert.MODID)
public class GoetyFocusRevert {

    public static final String MODID = "goety_finesse";
    public static final String VERSION = "1.16";

    public static final Logger LOGGER = LogManager.getLogger(MODID);

    public GoetyFocusRevert() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, GoetyFocusRevertConfig.SPEC, "goety_finesse-common.toml");
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::commonSetup);
        ModMenuTypes.MENU_TYPES.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModEnchantments.ENCHANTMENTS.register(FMLJavaModLoadingContext.get().getModEventBus());
        LOGGER.info("[{}] {} constructed: Goety Finesse (wand/focus revert, focus-bag storage, alerts, tesseract enchantments, soul pendant, voodoo doll, arca compass revive points, soul candle growth, worked-block hopper upgrade support, friendly servant explosion filtering, grimoire GUI)", MODID, VERSION);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::init);
        LOGGER.info("[{}] setup done: 52 base mixins loaded (51 common + 1 client) + 5 optional Goety Ominous piglin mixins when goetyominous is present, Z opens the held wand's focus-bag storage screen, hunting countdown + wight location HUD active, Taglock Kit target HUD + lethal servant swap active, Arca Compass personal revive point + return-to-last-pull active, tesseract enchantments registered, soul pendant active (vanilla cooldown bar, all effects locked during cooldown, eat at full hunger, revive grants 5s login invulnerability, lich extra heal for 50 soul), modded IItemHandler container compatibility active (IllagerChestGoal, Excavator, MudGolem, stack-upgrade safe transfers capped at one normal stack per interaction, store batching, Goety Ominous piglin servants soft compat, workstation upgrades in Sophisticated Storage/Backpacks/Traveler's Backpack accepted by furnace/crafting goals), AAACat Eden Staff soft compatibility active, soul candle growth (mild exponential 1.5x per 5s active supply, cap 16, reset on >5s gap, clamped to cursed cage soul) active, Goety hopper-accessible workstations exposed to container-aware hopper upgrades, explosions from owned servants no longer damage or knock back their own side, End/Adept Nether/Expert Nether ritual site rules adjusted, Goety's original necromancer summon approach/12-block range behaviour active (Drowned still has no MoveToSummonGoal but its 12-block gate is restored), Black Beast day-strength thresholds configurable (15/30 days default) and no longer suppressed by clear daytime sunlight, Drowned Necromancer Trident Storm lock aligned to 2.5s animation, summon recovery ends on cast tick, Steam Rapid Fire volley interval configurable (default 12 ticks vs 18), Warlock/Warlock Servant skip redundant Berserk Fungus buffs while the ally already has Speed/Strength/Nausea, Necro Brazier ITEM_HANDLER made hopper-upgrade safe (simulate predicts only one item per transfer)", MODID);
    }
}
