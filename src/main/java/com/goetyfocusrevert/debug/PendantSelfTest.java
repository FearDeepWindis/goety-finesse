package com.goetyfocusrevert.debug;

import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.events.LichEvents;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.LichdomHelper;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.SEHelper;
import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.mixin.ServerPlayerInvulnerabilityAccessor;
import com.goetyfocusrevert.util.PendantOfHungerHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * 只在启动参数带 -Dgoetyfocusrevert.pendanttest=1 时生效：进入世界 100 tick 后
 * 自动穿戴一只饥饿吊坠并依次验证装备查找、自动喂食、灵魂分流、致命保护与冷却锁定。
 * 只用于副本测试存档。
 */
@Mod.EventBusSubscriber(modid = GoetyFocusRevert.MODID)
public final class PendantSelfTest {

    private static final Logger LOG = LogManager.getLogger("goetyfocusrevert-pendanttest");

    private static int ticks = 0;
    private static boolean done = false;

    private PendantSelfTest() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || done) {
            return;
        }
        if (System.getProperty("goetyfocusrevert.pendanttest") == null) {
            return;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        java.util.List<ServerPlayer> players = server.m_6846_().m_11314_();
        if (players.isEmpty()) {
            return;
        }
        ticks++;
        if (ticks < 100) {
            return;
        }
        done = true;
        try {
            run(players.get(0));
        } catch (Throwable t) {
            LOG.error("[pendanttest] EXCEPTION", t);
        }
    }

    private static void run(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        player.m_143403_(GameType.SURVIVAL);

        ItemStack pendantStack = new ItemStack(ModItems.PENDANT_OF_HUNGER.get());
        CuriosApi.getCuriosInventory(player).ifPresent(handler -> handler.setEquippedCurio("necklace", 0, pendantStack));
        ItemStack equipped = PendantOfHungerHelper.getEquipped(player);
        LOG.info("[pendanttest] equipped={} soul={} capacity={} wearing={}",
                equipped.m_41778_(), PendantOfHungerHelper.getSoul(equipped),
                PendantOfHungerHelper.capacity(), PendantOfHungerHelper.isWearingPendant(player));
        if (equipped.m_41619_()) {
            LOG.info("[pendanttest] ABORT: Curios equipping did not produce a worn pendant");
            return;
        }

        // 1) 让 Curios 的 ItemStack.inventoryTick 走 PendantOfHungerItem.inventoryTick：
        //    应取消原版腐肉逻辑，改成 100 灵魂换 2 点饥饿值 + 3 点饱和度。
        FoodData food = player.m_36324_();
        food.m_38705_(10);
        food.m_38717_(0.0F);
        PendantOfHungerHelper.setSoul(equipped, 500);
        equipped.m_41666_(level, player, 0, true);
        LOG.info("[pendanttest] inventoryTick feed: food={} expected=12 | saturation={} expected=3.0 | soul={} expected=400",
                food.m_38702_(), food.m_38722_(), PendantOfHungerHelper.getSoul(equipped));

        // 2) 击杀灵魂分流（直接调用 helper 验证算术；SEHelperSoulMixin 是否挂上由启动日志负责）
        //    先把玩家灵魂降到 5000，避免测试时被最大灵魂上限截断而看不出 +50
        SEHelper.decreaseSoulsNoDiscount(player, Math.max(0, SEHelper.getSoulAmountInt(player) - 5000));
        PendantOfHungerHelper.setSoul(equipped, 0);
        int seBefore = SEHelper.getSoulAmountInt(player);
        PendantOfHungerHelper.routeKillSouls(player, 100);
        int seAfter = SEHelper.getSoulAmountInt(player);
        LOG.info("[pendanttest] routing: pendantSoul={} expected=50 | playerSE {}->{} expected +50",
                PendantOfHungerHelper.getSoul(equipped), seBefore, seAfter);

        // 3) 未超过 80%（8000/10000）时不能触发续命
        food.m_38705_(20);
        food.m_38717_(5.0F);
        PendantOfHungerHelper.setSoul(equipped, 8000);
        PendantOfHungerHelper.clearCooldown(player);
        boolean lowSoulRevive = PendantOfHungerHelper.tryRevive(player, equipped, level);
        LOG.info("[pendanttest] revive threshold: soul=8000/10000 result={} expected=false", lowSoulRevive);
        LOG.info("[pendanttest] eat at full hunger: canEat={} expected=true", player.m_36391_(false));

        // 4) 致命伤害：9000/10000 + 2 点血 + 1000 点玩家攻击 → 吊坠续命（优先于图腾/灵魂方舟）
        //    续命后应获得 100 tick 原版登录保护式无敌，且第二次 1000 伤害被该无敌挡下。
        PendantOfHungerHelper.setSoul(equipped, 9000);
        player.m_21153_(2.0F);
        float maxHealth = player.m_21233_();
        boolean hurt = player.m_6469_(level.m_269111_().m_269036_(player, player), 1000.0F);
        int invulnerableTicks = ((ServerPlayerInvulnerabilityAccessor) player).goetyfocusrevert$getSpawnInvulnerableTime();
        boolean hurtWhileInvulnerable = player.m_6469_(level.m_269111_().m_269036_(player, player), 1000.0F);
        LOG.info("[pendanttest] revive: hurtReturn={} alive={} health={} expected={} maxHealth={} soul={} expected=0 cooldown={} expected=true invulnerability={} expected=100 secondHurt={} expected=false",
                hurt, player.m_6084_(), player.m_21223_(), Math.max(1.0F, maxHealth * 0.3F), maxHealth,
                PendantOfHungerHelper.getSoul(equipped),
                PendantOfHungerHelper.isOnCooldown(player), invulnerableTicks, hurtWhileInvulnerable);

        // 5) 冷却期间：所有效果关闭（不喂食、不吸收灵魂、不能满饱食进食）
        food.m_38705_(10);
        food.m_38717_(0.0F);
        PendantOfHungerHelper.setSoul(equipped, 1000);
        equipped.m_41666_(level, player, 0, true);
        LOG.info("[pendanttest] cooldown feed: food={} expected=10 | soul={} expected=1000",
                food.m_38702_(), PendantOfHungerHelper.getSoul(equipped));
        //    满饱食度检查前必须把饥饿值设为 20，否则原版 canEat 本来就返回 true
        food.m_38705_(20);
        food.m_38717_(5.0F);
        LOG.info("[pendanttest] cooldown eat at full hunger: canEat={} expected=false", player.m_36391_(false));
        SEHelper.decreaseSoulsNoDiscount(player, Math.max(0, SEHelper.getSoulAmountInt(player) - 5000));
        seBefore = SEHelper.getSoulAmountInt(player);
        PendantOfHungerHelper.routeKillSouls(player, 100);
        seAfter = SEHelper.getSoulAmountInt(player);
        LOG.info("[pendanttest] cooldown absorb: pendantSoul={} expected=1000 | playerSE {}->{} expected +100",
                PendantOfHungerHelper.getSoul(equipped), seBefore, seAfter);

        // 6) 巫妖：每次基础回血（玩家自身灵魂支付 Goety 的 LichHealCost）后，
        //    再消耗吊坠 50 灵魂追加一次相同回血；冷却期间只保留基础回血。
        try {
            PendantOfHungerHelper.clearCooldown(player);
            LichdomHelper.setLich(player, true);
            LichdomHelper.setSmited(player, 0);
            int healCost = MainConfig.LichHealCost.get();
            double healAmount = MainConfig.LichHealAmount.get();
            SEHelper.decreaseSoulsNoDiscount(player, SEHelper.getSoulAmountInt(player));
            SEHelper.increaseSouls(player, healCost);
            PendantOfHungerHelper.setSoul(equipped, 100);
            player.m_21153_(Math.max(1.0F, player.m_21233_() - 2.0F));
            int period = MathHelper.secondsToTicks(MainConfig.LichHealSeconds.get()) + 1;
            player.f_19797_ = period;
            float healthBefore = player.m_21223_();
            int seBeforeLich = SEHelper.getSoulAmountInt(player);
            LichEvents.onPlayerLichdom(new TickEvent.PlayerTickEvent(TickEvent.Phase.END, player));
            LOG.info("[pendanttest] lich extra heal: enabled={} healCost={} playerSE {}->{} expected -{} | pendantSoul={} expected=50 | health {}->{} expected +{} (base + extra)",
                    MainConfig.LichSoulHeal.get(), healCost, seBeforeLich, SEHelper.getSoulAmountInt(player), healCost,
                    PendantOfHungerHelper.getSoul(equipped), healthBefore, player.m_21223_(),
                    Math.min(player.m_21233_(), healthBefore + (float) (healAmount * 2.0)) - healthBefore);

            PendantOfHungerHelper.startCooldown(player);
            SEHelper.increaseSouls(player, healCost);
            PendantOfHungerHelper.setSoul(equipped, 100);
            player.m_21153_(Math.max(1.0F, player.m_21233_() - 2.0F));
            player.f_19797_ = period;
            healthBefore = player.m_21223_();
            seBeforeLich = SEHelper.getSoulAmountInt(player);
            LichEvents.onPlayerLichdom(new TickEvent.PlayerTickEvent(TickEvent.Phase.END, player));
            LOG.info("[pendanttest] lich cooldown: playerSE {}->{} expected -{} | pendantSoul={} expected=100 | health {}->{} expected +{} only",
                    seBeforeLich, SEHelper.getSoulAmountInt(player), healCost, PendantOfHungerHelper.getSoul(equipped),
                    healthBefore, player.m_21223_(), healAmount);
            PendantOfHungerHelper.clearCooldown(player);
        } catch (Throwable t) {
            LOG.error("[pendanttest] lich extra heal test error", t);
        }

        verifyChestCompat();

        LOG.info("[pendanttest] DONE");
    }

    /** 触发四个箱子兼容 Mixin 目标类加载（让 Mixin 应用错误在测试里暴露）并检查 IItemHandler 包装。 */
    private static void verifyChestCompat() {
        String[] classes = {
                "com.Polarice3.Goety.common.entities.ai.IllagerChestGoal",
                "com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant",
                "com.Polarice3.Goety.common.entities.ally.illager.raider.Prisoner",
                "com.Polarice3.Goety.common.blocks.entities.OminousDecreeBlockEntity",
                "com.Polarice3.Goety.common.items.WaystoneItem"
        };
        for (String name : classes) {
            try {
                Class.forName(name);
                LOG.info("[pendanttest] chest mixin target loaded: {}", name);
            } catch (Throwable t) {
                LOG.error("[pendanttest] chest mixin target FAILED: " + name, t);
            }
        }
        try {
            net.minecraftforge.items.ItemStackHandler handler = new net.minecraftforge.items.ItemStackHandler(3);
            handler.setStackInSlot(0, new ItemStack(ModItems.ALARMING_CHARM.get(), 5));
            com.goetyfocusrevert.util.ItemHandlerContainer container =
                    new com.goetyfocusrevert.util.ItemHandlerContainer(handler, () -> { });
            ItemStack viaGet = container.m_8020_(0);
            viaGet.m_41620_(2);
            container.m_6596_();
            int remaining = handler.getStackInSlot(0).m_41613_();
            container.m_6836_(1, new ItemStack(ModItems.PENDANT_OF_HUNGER.get(), 2));
            int setCount = handler.getStackInSlot(1).m_41613_();
            container.m_6836_(2, new ItemStack(ModItems.ALARMING_CHARM.get(), 1));
            container.m_7407_(2, 1);
            boolean removed = handler.getStackInSlot(2).m_41619_();
            LOG.info("[pendanttest] ItemHandlerContainer shrink {} expected 3 | setItem {} expected 2 | remove {} expected true",
                    remaining, setCount, removed);
        } catch (Throwable t) {
            LOG.error("[pendanttest] ItemHandlerContainer test error", t);
        }
        verifySophisticatedChest();
    }

    /** 在测试世界放一个精妙存储箱子，确认其 IItemHandler 能力能被包装成 Container 并通过 ChestBlockEntity 代理检查。 */
    private static void verifySophisticatedChest() {
        try {
            net.minecraft.server.MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server == null || server.m_6846_().m_11314_().isEmpty()) {
                return;
            }
            ServerPlayer player = server.m_6846_().m_11314_().get(0);
            ServerLevel level = (ServerLevel) player.m_9236_();
            net.minecraft.world.level.block.Block chestBlock =
                    net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(
                            new net.minecraft.resources.ResourceLocation("sophisticatedstorage", "chest"));
            if (chestBlock == null) {
                LOG.info("[pendanttest] sophisticatedstorage:chest not present (skipped)");
                return;
            }
            net.minecraft.core.BlockPos pos = player.m_20183_().m_7918_(2, 0, 0);
            level.m_7731_(pos, chestBlock.m_49966_(), 3);
            net.minecraft.world.level.block.entity.BlockEntity be = level.m_7702_(pos);
            net.minecraft.world.Container container = com.goetyfocusrevert.util.ChestCompat.getContainer(be);
            Object proxy = com.goetyfocusrevert.util.ChestCompat.toChestProxy(be);
            LOG.info("[pendanttest] sophisticated chest: be={} container={} proxyIsVanillaChest={}",
                    be == null ? "null" : be.getClass().getName(),
                    container != null,
                    proxy instanceof net.minecraft.world.level.block.entity.ChestBlockEntity);
            if (container != null) {
                container.m_6836_(0, new ItemStack(ModItems.ALARMING_CHARM.get(), 1));
                LOG.info("[pendanttest] sophisticated chest: size={} slot0={}",
                        container.m_6643_(), container.m_8020_(0).m_41778_());
            }
        } catch (Throwable t) {
            LOG.error("[pendanttest] sophisticated chest test error", t);
        }
    }
}
