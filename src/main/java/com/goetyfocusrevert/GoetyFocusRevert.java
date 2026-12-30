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
 * 魔杖/聚晶回退、Z 键聚晶包储存界面、玩家告警 HUD、奥术方匣附魔、饥饿吊坠、
 * 方舟指针、巫毒娃娃、仪式条件、三书界面与死灵法师/暗兽调整等。
 * 大部分改动可通过 config/goety_finesse-common.toml 单独开关或回退。
 *
 * 全部行为通过 Mixin 覆写 Goety 自身的类实现，不改动 Goety 的 jar。
 */
@Mod(GoetyFocusRevert.MODID)
public class GoetyFocusRevert {

    public static final String MODID = "goety_finesse";
    public static final String VERSION = "1.16.5";

    public static final Logger LOGGER = LogManager.getLogger(MODID);

    public GoetyFocusRevert() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, GoetyFocusRevertConfig.SPEC, "goety_finesse-common.toml");
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::commonSetup);
        ModMenuTypes.MENU_TYPES.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModEnchantments.ENCHANTMENTS.register(FMLJavaModLoadingContext.get().getModEventBus());
        LOGGER.info("[{}] {} constructed: Goety Finesse (config-driven QoL: optional wand/focus revert, focus-bag storage, alerts, tesseract enchantments, soul pendant, voodoo doll, arca compass revive points, soul candle growth toggle, worked-block hopper upgrade support, friendly servant explosion filtering, grimoire GUI, ritual options, necromancer/black beast/drowned/warlock options)", MODID, VERSION);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::init);
        LOGGER.info("[{}] setup done: 52 base mixins loaded (51 common + 1 client) + 5 optional Goety Ominous piglin mixins when goetyominous is present; all switchable behaviour is controlled by config/goety_finesse-common.toml (defaults: every feature of this mod is ON (focus revert, alerts, pendant/arca/voodoo, soul candle growth, ritual adjustments, grimoire screen, no 12-block necromancer summon limit, Black Beast custom 15/30-day thresholds with no sunlight suppression, Drowned Necromancer tweaks, Warlock buff-skip); each feature can be reverted to Goety original via its config option)", MODID);
    }
}
