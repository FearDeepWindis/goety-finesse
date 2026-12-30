package com.goetyfocusrevert.command;

import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import com.goetyfocusrevert.event.HuntWarningManager;
import com.goetyfocusrevert.event.WightHintManager;
import com.goetyfocusrevert.network.ModNetwork;
import com.goetyfocusrevert.util.PendantOfHungerHelper;
import com.Polarice3.Goety.common.events.WightSpawner;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * In-game test helpers for the hunt warning and wight hint HUDs.
 *
 * These commands only exercise the features; they do not change the natural Goety spawn path.
 * /goety_finesse hud    - show both HUD elements for the configured durations without spawning anything
 * /goety_finesse hunt [seconds] - schedule a real delayed hunt (default uses the configured lead)
 * /goety_finesse wight  - run one natural WightSpawner.summonWight for the player (tests the hint path)
 * /goety_finesse pendant [soul] - set the equipped Pendant of Hunger's soul energy (default: fill to capacity)
 */
@Mod.EventBusSubscriber(modid = GoetyFocusRevert.MODID)
public final class TestCommands {

    private TestCommands() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(build("goety_finesse"));
        event.getDispatcher().register(build("gfr"));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> build(String name) {
        return Commands.m_82127_(name)
                .then(Commands.m_82127_("hud")
                        .executes(context -> hud(context.getSource())))
                .then(Commands.m_82127_("hunt")
                        .requires(source -> source.m_6761_(2))
                        .executes(context -> hunt(context.getSource(), defaultHuntSeconds()))
                        .then(Commands.m_82129_("seconds", IntegerArgumentType.integer(1, 3600))
                                .executes(context -> hunt(context.getSource(), IntegerArgumentType.getInteger(context, "seconds")))))
                .then(Commands.m_82127_("wight")
                        .requires(source -> source.m_6761_(2))
                        .executes(context -> wight(context.getSource())))
                .then(Commands.m_82127_("pendant")
                        .requires(source -> source.m_6761_(2))
                        .executes(context -> pendant(context.getSource(), -1))
                        .then(Commands.m_82129_("soul", IntegerArgumentType.integer(0, 1000000))
                                .executes(context -> pendant(context.getSource(),
                                        IntegerArgumentType.getInteger(context, "soul")))));
    }

    private static int defaultHuntSeconds() {
        int ticks = GoetyFocusRevertConfig.HUNT_WARNING_TICKS.get();
        return ticks > 0 ? Math.max(1, ticks / 20) : 60;
    }

    private static int hud(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.m_81375_();
        int huntTicks = GoetyFocusRevertConfig.HUNT_WARNING_TICKS.get();
        if (huntTicks <= 0) {
            huntTicks = 200;
        }
        int wightTicks = GoetyFocusRevertConfig.WIGHT_HINT_TICKS.get();
        if (wightTicks <= 0) {
            wightTicks = 200;
        }
        ModNetwork.sendHuntWarning(player, huntTicks);
        ModNetwork.sendWightHint(player, player.m_20185_(), player.m_20186_(), player.m_20189_(), wightTicks);
        source.m_288197_(() -> Component.m_237115_("command.goety_finesse.hud"), false);
        return 1;
    }

    private static int hunt(CommandSourceStack source, int seconds) throws CommandSyntaxException {
        ServerPlayer player = source.m_81375_();
        int leadTicks = Math.max(1, seconds) * 20;
        HuntWarningManager.scheduleTest(player, leadTicks);
        source.m_288197_(() -> Component.m_237110_("command.goety_finesse.hunt", seconds), false);
        return 1;
    }

    private static int wight(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.m_81375_();
        ServerLevel level = (ServerLevel) player.m_9236_();
        WightHintManager.beginNaturalTick();
        boolean spawned;
        try {
            WightHintManager.captureNaturalTrigger(player);
            spawned = WightSpawner.summonWight(level, player, 20);
        } finally {
            WightHintManager.endNaturalTick();
        }
        if (spawned) {
            source.m_288197_(() -> Component.m_237115_("command.goety_finesse.wight.ok"), false);
            return 1;
        }
        source.m_81352_(Component.m_237115_("command.goety_finesse.wight.fail"));
        return 0;
    }

    private static int pendant(CommandSourceStack source, int soul) throws CommandSyntaxException {
        ServerPlayer player = source.m_81375_();
        ItemStack pendant = PendantOfHungerHelper.getEquipped(player);
        if (pendant.m_41619_()) {
            source.m_81352_(Component.m_237115_("command.goety_finesse.pendant.none"));
            return 0;
        }
        int target = soul < 0 ? PendantOfHungerHelper.capacity() : Math.min(soul, PendantOfHungerHelper.capacity());
        PendantOfHungerHelper.setSoul(pendant, target);
        int now = PendantOfHungerHelper.getSoul(pendant);
        source.m_288197_(() -> Component.m_237110_("command.goety_finesse.pendant.set",
                now, PendantOfHungerHelper.capacity()), false);
        return 1;
    }
}
