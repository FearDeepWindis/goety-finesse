package com.goetyfocusrevert.debug;

import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.illager.PillagerServant;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.magic.TaglockKit;
import com.goetyfocusrevert.mixin.ServerPlayerInvulnerabilityAccessor;
import com.goetyfocusrevert.util.VoodooDollHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Self-test for the Taglock Kit ("voodoo doll") HUD and lethal-damage swap.
 * Enabled with -Dgoetyfocusrevert.voodootest=1.
 */
@Mod.EventBusSubscriber(modid = com.goetyfocusrevert.GoetyFocusRevert.MODID)
public final class VoodooDollSelfTest {

    private static final Logger LOGGER = LogManager.getLogger("goetyfocusrevert");
    private static final boolean ENABLED = System.getProperty("goetyfocusrevert.voodootest") != null;
    private static int ticks;
    private static int phase;
    private static double startX;
    private static double startY;
    private static double startZ;
    private static double servantStartX;
    private static double servantStartY;
    private static double servantStartZ;

    private VoodooDollSelfTest() {
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (!ENABLED || event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) {
            return;
        }
        ServerPlayer player = null;
        for (ServerPlayer candidate : level.m_6907_()) {
            if (!candidate.m_6084_()) {
                continue;
            }
            player = candidate;
            break;
        }
        if (player == null) {
            return;
        }
        ticks++;
        if (phase == 0 && ticks >= 100) {
            phase = 1;
            setup(level, player);
        } else if (phase == 1 && ticks >= 130) {
            phase = 2;
            LOGGER.info("[voodootest] holding doll HUD state sent; waiting for lethal damage test");
        } else if (phase == 2 && ticks >= 140) {
            phase = 3;
            lethalTest(level, player);
        } else if (phase == 3 && ticks >= 160) {
            phase = 4;
            LOGGER.info("[voodootest] DONE");
        }
    }

    private static void setup(ServerLevel level, ServerPlayer player) {
        player.m_143403_(GameType.SURVIVAL);
        player.m_21153_(20.0F);
        startX = player.m_20185_();
        startY = player.m_20186_();
        startZ = player.m_20189_();

        PillagerServant servant = ModEntityType.PILLAGER_SERVANT.get().m_20615_(level);
        if (servant == null) {
            LOGGER.info("[voodootest] FAIL: could not create servant");
            phase = 4;
            return;
        }
        servantStartX = startX + 6.0D;
        servantStartY = startY;
        servantStartZ = startZ + 6.0D;
        servant.m_6034_(servantStartX, servantStartY, servantStartZ);
        ((IServant) servant).setTrueOwner(player);
        boolean added = level.m_7967_(servant);

        Inventory inventory = player.m_150109_();
        ItemStack doll = new ItemStack(ModItems.TAGLOCK_KIT.get(), 3);
        TaglockKit.setEntity(doll, servant);
        inventory.m_6836_(0, doll);
        player.m_150109_().f_35977_ = 0;
        LOGGER.info("[voodootest] setup: doll count={} bound={} servant={} added={} lookup={}",
                doll.m_41613_(), TaglockKit.hasEntity(doll), servant.m_5446_().getString(), added,
                TaglockKit.getEntity(doll) == null ? "null" : TaglockKit.getEntity(doll).m_5446_().getString());
        LOGGER.info("[voodootest] holding doll in main hand for HUD packets");
    }

    private static void lethalTest(ServerLevel level, ServerPlayer player) {
        Inventory inventory = player.m_150109_();
        ItemStack dollBefore = inventory.m_8020_(0);
        int beforeCount = dollBefore.m_41613_();
        LivingEntity beforeTarget = TaglockKit.hasEntity(dollBefore) ? TaglockKit.getEntity(dollBefore) : null;
        LOGGER.info("[voodootest] before: health={} dollCount={} bound={} target={} cooldown={} invuln={}",
                player.m_21223_(), beforeCount,
                TaglockKit.hasEntity(dollBefore),
                beforeTarget == null ? "null" : beforeTarget.m_5446_().getString(),
                player.m_36335_().m_41519_(ModItems.TAGLOCK_KIT.get()),
                ((ServerPlayerInvulnerabilityAccessor) player).goetyfocusrevert$getSpawnInvulnerableTime());
        player.m_6469_(level.m_269111_().m_269264_(), 1000.0F);
        double newX = player.m_20185_();
        double newY = player.m_20186_();
        double newZ = player.m_20189_();
        ItemStack dollAfter = inventory.m_8020_(0);
        LOGGER.info("[voodootest] after: health={} alive={} pos=({},{},{}) expectedNearServant=({},{},{}) dollCount={} cooldown={} invuln={}",
                player.m_21223_(), player.m_6084_(),
                String.format("%.2f", newX), String.format("%.2f", newY), String.format("%.2f", newZ),
                String.format("%.2f", servantStartX), String.format("%.2f", servantStartY), String.format("%.2f", servantStartZ),
                dollAfter.m_41613_(),
                player.m_36335_().m_41519_(ModItems.TAGLOCK_KIT.get()),
                ((ServerPlayerInvulnerabilityAccessor) player).goetyfocusrevert$getSpawnInvulnerableTime());
    }
}
