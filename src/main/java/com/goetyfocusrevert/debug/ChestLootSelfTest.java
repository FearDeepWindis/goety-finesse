package com.goetyfocusrevert.debug;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.api.entities.IMobCrafter;
import com.Polarice3.Goety.api.entities.ally.illager.ILooter;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ai.IllagerChestGoal;
import com.Polarice3.Goety.common.entities.ai.IllagerLootFoodChestGoal;
import com.Polarice3.Goety.common.entities.ai.IllagerLootItemsChestGoal;
import com.Polarice3.Goety.common.entities.ai.IllagerPutFoodChestGoal;
import com.Polarice3.Goety.common.entities.ai.IllagerPutLootChestGoal;
import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import com.Polarice3.Goety.common.entities.ally.illager.CrusherServant;
import com.Polarice3.Goety.common.entities.ally.illager.ExcavatorServant;
import com.Polarice3.Goety.common.entities.ally.illager.ImperialGuardServant;
import com.Polarice3.Goety.common.entities.ally.illager.PillagerServant;
import com.Polarice3.Goety.common.entities.ally.illager.VindicatorChefServant;
import com.Polarice3.Goety.common.entities.ally.illager.raider.Prisoner;
import com.Polarice3.Goety.common.entities.ally.golem.MudGolem;
import com.Polarice3.Goety.common.items.ModItems;
import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.util.ChestCompat;
import com.goetyfocusrevert.util.WorkstationCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 只在启动参数带 -Dgoetyfocusrevert.chesttest=1 时生效：进入世界 100 tick 后
 * 直接驱动 Goety 灾厄仆从的箱子搜刮目标，对比原版箱子、精妙存储箱子与
 * 带堆叠升级的精妙存储箱子的结果，用于排查物品丢失/拿不了的问题。
 * 只用于副本测试存档。
 */
@Mod.EventBusSubscriber(modid = GoetyFocusRevert.MODID)
public final class ChestLootSelfTest {

    private static final Logger LOG = LogManager.getLogger("goetyfocusrevert-chesttest");

    private static int ticks = 0;
    private static boolean done = false;

    private ChestLootSelfTest() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || done) {
            return;
        }
        if (System.getProperty("goetyfocusrevert.chesttest") == null) {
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
            LOG.error("[chesttest] EXCEPTION", t);
        }
    }

    private static void run(ServerPlayer player) throws Exception {
        ServerLevel level = (ServerLevel) player.m_9236_();
        player.m_143403_(GameType.SURVIVAL);

        Block sophChest = block("sophisticatedstorage", "chest");
        Item upgrade = item("sophisticatedstorage", "stack_upgrade_tier_1");
        Block vanillaChest = block("minecraft", "chest");
        LOG.info("[chesttest] sophisticatedstorage:chest={} upgrade={}", sophChest != null, upgrade != null);

        BlockPos base = player.m_20183_();

        // 1) 原版箱子对照组
        BlockPos vanillaPos = base.m_7918_(4, 0, 4);
        if (vanillaChest != null) {
            level.m_7731_(vanillaPos, vanillaChest.m_49966_(), 3);
            BlockEntity vanillaBe = level.m_7702_(vanillaPos);
            if (vanillaBe instanceof Container vc) {
                vc.m_6836_(0, new ItemStack(item("minecraft", "cooked_beef"), 12));
                vc.m_6836_(1, new ItemStack(ModItems.SOUL_HEALER.get(), 16));
                vc.m_6836_(2, new ItemStack(item("minecraft", "iron_ingot"), 16));
                vc.m_6836_(3, new ItemStack(item("minecraft", "iron_pickaxe"), 1));
                vc.m_6596_();
            }
            runBaseline(level, player, vanillaPos, "vanilla");
        }

        if (sophChest == null) {
            LOG.info("[chesttest] sophisticatedstorage not present, skip soph scenarios");
            LOG.info("[chesttest] DONE");
            return;
        }

        // 2) 精妙存储箱子，无升级，普通数量
        BlockPos plainPos = base.m_7918_(8, 0, 4);
        IItemHandler plainHandler = placeSophChest(level, plainPos, sophChest, null);
        if (plainHandler != null) {
            LOG.info("[chesttest] plain soph limit0={} slots={}", plainHandler.getSlotLimit(0), plainHandler.getSlots());
            set(plainHandler, 0, item("minecraft", "cooked_beef"), 16);
            set(plainHandler, 1, ModItems.SOUL_HEALER.get(), 16);
            set(plainHandler, 2, item("minecraft", "iron_ingot"), 16);
            set(plainHandler, 3, item("minecraft", "iron_pickaxe"), 1);
            bindAndCanUse(level, player, plainPos, "soph plain", false);
            runBaseline(level, player, plainPos, "soph");
        }

        // 3) 精妙存储箱子 + 堆叠升级（槽上限应变为 128）
        BlockPos upgradedPos = base.m_7918_(12, 0, 4);
        IItemHandler upgradedHandler = placeSophChest(level, upgradedPos, sophChest, upgrade);
        if (upgradedHandler != null) {
            int limit = upgradedHandler.getSlotLimit(0);
            LOG.info("[chesttest] upgraded soph limit0={} expected=128 slots={}", limit, upgradedHandler.getSlots());
            set(upgradedHandler, 0, item("minecraft", "cooked_beef"), 100);
            set(upgradedHandler, 1, ModItems.SOUL_HEALER.get(), 100);
            set(upgradedHandler, 2, item("minecraft", "iron_ingot"), 100);
            set(upgradedHandler, 3, ModItems.OMINOUS_SADDLE.get(), 70);
            set(upgradedHandler, 4, ModItems.REPAIR_PUTTY.get(), 100);
            set(upgradedHandler, 5, item("minecraft", "raw_iron"), 100);
            set(upgradedHandler, 6, item("minecraft", "beef"), 100);
            set(upgradedHandler, 7, item("minecraft", "iron_pickaxe"), 70);
            bindAndCanUse(level, player, upgradedPos, "soph upgraded", true);
            runUpgradedScenarios(level, player, upgradedPos, upgradedHandler);
        }

        BlockPos putPos = base.m_7918_(-4, 0, 4);
        IItemHandler putHandler = placeSophChest(level, putPos, sophChest, upgrade);
        if (putHandler != null) {
            LOG.info("[chesttest] put chest limit0={} slots={}", putHandler.getSlotLimit(0), putHandler.getSlots());
            runPutScenarios(level, player, putPos, putHandler);
        }

        if (net.minecraftforge.fml.ModList.get().isLoaded("goetyominous")) {
            verifyOminous(level, player, sophChest, upgrade);
        }

        runWorkstationScenarios(level, player, sophChest);
        runTravelersWorkstationScenarios(level, player);

        LOG.info("[chesttest] DONE");
    }

    private static void runWorkstationScenarios(ServerLevel level, ServerPlayer player, Block sophChest) {
        BlockPos base = player.m_20183_().m_7918_(-4, 0, -4);
        try {
            // Smelting upgrade: accepted by Crusher and Chef as a furnace.
            Item smelting = item("sophisticatedstorage", "smelting_upgrade");
            if (smelting != null) {
                BlockPos pos = base;
                if (placeSophChest(level, pos, sophChest, smelting) != null) {
                    testFurnaceWorkstation(level, player, pos, "smelting", true, true);
                }
                clear(level, pos);
            }
            // Smoking upgrade: Chef accepts smokers, Crusher does not.
            Item smoking = item("sophisticatedstorage", "smoking_upgrade");
            if (smoking != null) {
                BlockPos pos = base.m_7918_(0, 0, 4);
                if (placeSophChest(level, pos, sophChest, smoking) != null) {
                    testFurnaceWorkstation(level, player, pos, "smoking", false, true);
                }
                clear(level, pos);
            }
            // Blasting upgrade: Crusher accepts blast furnaces, Chef does not.
            Item blasting = item("sophisticatedstorage", "blasting_upgrade");
            if (blasting != null) {
                BlockPos pos = base.m_7918_(4, 0, 0);
                if (placeSophChest(level, pos, sophChest, blasting) != null) {
                    testFurnaceWorkstation(level, player, pos, "blasting", true, false);
                }
                clear(level, pos);
            }
            // Crafting upgrade: Chef accepts a crafting table.
            Item crafting = item("sophisticatedstorage", "crafting_upgrade");
            if (crafting != null) {
                BlockPos pos = base.m_7918_(0, 0, 8);
                if (placeSophChest(level, pos, sophChest, crafting) != null) {
                    testCraftWorkstation(level, player, pos, "crafting chest", sophChest, crafting, false);
                }
                clear(level, pos);
            }
            // Anvil upgrade on a container is its own anvil-type workstation for
            // servants whose isCraftTable accepts anvils (Crusher / Piglin Forger).
            Item anvil = item("sophisticatedbackpacks", "anvil_upgrade");
            if (anvil != null) {
                BlockPos pos = base.m_7918_(4, 0, 8);
                if (placeSophChest(level, pos, sophChest, anvil) != null) {
                    testCraftWorkstation(level, player, pos, "anvil chest", sophChest, anvil, true);
                }
                clear(level, pos);
            }
        } catch (Throwable t) {
            LOG.error("[chesttest] workstation ERROR", t);
        }
    }

    private static void runTravelersWorkstationScenarios(ServerLevel level, ServerPlayer player) {
        Block backpackBlock = block("travelersbackpack", "standard");
        Item backpackItem = item("travelersbackpack", "standard");
        if (backpackBlock == null || backpackItem == null) {
            LOG.info("[chesttest] travelersbackpack not present, skip traveler scenarios");
            return;
        }
        BlockPos base = player.m_20183_().m_7918_(20, 0, -4);
        try {
            testTravelerFurnace(level, player, base, backpackBlock, backpackItem,
                    "travelers furnace", "furnace_upgrade", true, true);
            testTravelerFurnace(level, player, base.m_7918_(0, 0, 4), backpackBlock, backpackItem,
                    "travelers smoker", "smoker_upgrade", false, true);
            testTravelerFurnace(level, player, base.m_7918_(4, 0, 0), backpackBlock, backpackItem,
                    "travelers blast furnace", "blast_furnace_upgrade", true, false);
            BlockPos craftPos = base.m_7918_(0, 0, 8);
            if (placeTravelersBackpack(level, craftPos, backpackBlock, backpackItem,
                    item("travelersbackpack", "crafting_upgrade")) != null) {
                testCraftWorkstation(level, player, craftPos, "travelers crafting", backpackBlock,
                        item("travelersbackpack", "crafting_upgrade"), false);
            }
            clear(level, craftPos);
            BlockPos anvilPos = base.m_7918_(4, 0, 8);
            Item anvilUpgrade = item("travelersbackpack", "anvil_upgrade");
            if (anvilUpgrade != null && placeTravelersBackpack(level, anvilPos, backpackBlock, backpackItem,
                    anvilUpgrade) != null) {
                testCraftWorkstation(level, player, anvilPos, "travelers anvil", backpackBlock,
                        anvilUpgrade, true);
            }
            clear(level, anvilPos);
        } catch (Throwable t) {
            LOG.error("[chesttest] travelers workstation ERROR", t);
        }
    }

    private static void testTravelerFurnace(ServerLevel level, ServerPlayer player, BlockPos pos,
                                            Block block, Item backpackItem, String label,
                                            String upgradePath, boolean crusherExpected, boolean chefExpected) {
        Item upgrade = item("travelersbackpack", upgradePath);
        if (upgrade == null || placeTravelersBackpack(level, pos, block, backpackItem, upgrade) == null) {
            LOG.info("[chesttest] travelers {} skipped (upgrade missing={})", label, upgrade == null);
            return;
        }
        testFurnaceWorkstation(level, player, pos, label, crusherExpected, chefExpected);
        clear(level, pos);
    }

    private static Object placeTravelersBackpack(ServerLevel level, BlockPos pos, Block block,
                                                 Item backpackItem, Item upgrade) {
        try {
            level.m_7731_(pos, block.m_49966_(), 3);
            BlockEntity be = level.m_7702_(pos);
            if (be == null) {
                LOG.error("[chesttest] travelers no block entity at {}", pos);
                return null;
            }
            be.getClass().getMethod("setBackpack", ItemStack.class).invoke(be, new ItemStack(backpackItem));
            Object wrapper = be.getClass().getMethod("getWrapper").invoke(be);
            Object manager = wrapper.getClass().getMethod("getUpgradeManager").invoke(wrapper);
            Object handler = manager.getClass().getMethod("getUpgradesHandler").invoke(manager);
            if (!(handler instanceof IItemHandlerModifiable modifiable) || modifiable.getSlots() <= 0) {
                LOG.error("[chesttest] travelers upgrade handler unavailable");
                return null;
            }
            if (upgrade != null) {
                modifiable.setStackInSlot(0, new ItemStack(upgrade));
            }
            LOG.info("[chesttest] placed travelers backpack be={} upgradeSlots={} upgrade0={}",
                    be.getClass().getName(), modifiable.getSlots(), modifiable.getStackInSlot(0).m_41778_());
            return wrapper;
        } catch (Throwable t) {
            LOG.error("[chesttest] placeTravelersBackpack ERROR", t);
            return null;
        }
    }

    private static void clear(ServerLevel level, BlockPos pos) {
        try {
            level.m_7731_(pos, net.minecraft.world.level.block.Blocks.f_50016_.m_49966_(), 3);
        } catch (Throwable ignored) {
            // best-effort cleanup between workstation scenarios
        }
    }

    private static void testFurnaceWorkstation(ServerLevel level, ServerPlayer player, BlockPos pos,
                                              String label, boolean crusherExpected, boolean chefExpected) {
        try {
            CrusherServant crusher = ModEntityType.CRUSHER_SERVANT.get().m_20615_(level);
            ((IOwned) crusher).setTrueOwner(player);
            prepareNear(level, crusher, pos);
            setInv(crusher, item("minecraft", "raw_iron"), 0, 3);
            CrusherServant.SmeltingGoal<CrusherServant> smelt =
                    new CrusherServant.SmeltingGoal<>(crusher);
            BlockPos found = smelt.findFurnace();
            boolean canUse = smelt.m_8036_();
            boolean continueUse = smelt.m_8045_();
            LOG.info("[chesttest] workstation {} crusher expected={} found={} canUse={} continue={} compat={}",
                    label, crusherExpected, found, canUse, continueUse,
                    WorkstationCompat.isFurnace(level, pos, level.m_8055_(pos), crusher));
            if (found != null && crusherExpected) {
                runSmelt(smelt, level);
                LOG.info("[chesttest] workstation {} crusher after smelt inv={}", label, inv(crusher));
            } else {
                smelt.m_8041_();
            }

            VindicatorChefServant chef = ModEntityType.VINDICATOR_CHEF_SERVANT.get().m_20615_(level);
            ((IOwned) chef).setTrueOwner(player);
            prepareNear(level, chef, pos);
            setInv(chef, item("minecraft", "beef"), 0, 3);
            VindicatorChefServant.CookingGoal<VindicatorChefServant> cook =
                    new VindicatorChefServant.CookingGoal<>(chef);
            BlockPos chefFound = cook.findFurnace();
            boolean chefCanUse = cook.m_8036_();
            boolean chefContinue = cook.m_8045_();
            LOG.info("[chesttest] workstation {} chef expected={} found={} canUse={} continue={} compat={}",
                    label, chefExpected, chefFound, chefCanUse, chefContinue,
                    WorkstationCompat.isFurnace(level, pos, level.m_8055_(pos), chef));
            if (chefFound != null && chefExpected) {
                runSmelt(cook, level);
                LOG.info("[chesttest] workstation {} chef after cook inv={}", label, inv(chef));
            } else {
                cook.m_8041_();
            }
        } catch (Throwable t) {
            LOG.error("[chesttest] workstation " + label + " ERROR", t);
        }
    }

    private static void testCraftWorkstation(ServerLevel level, ServerPlayer player, BlockPos pos,
                                              String label, Block block, Item upgrade, boolean anvil) {
        try {
            VindicatorChefServant chef = ModEntityType.VINDICATOR_CHEF_SERVANT.get().m_20615_(level);
            ((IOwned) chef).setTrueOwner(player);
            prepareNear(level, chef, pos);
            VindicatorChefServant.CraftingGoal<VindicatorChefServant> craft =
                    new VindicatorChefServant.CraftingGoal<>(chef);
            BlockPos found = craft.findCraftTable();
            LOG.info("[chesttest] workstation {} chef craft expected={} found={} compat={}",
                    label, !anvil, found, WorkstationCompat.isCraftTable(level, pos, level.m_8055_(pos), chef));
            craft.m_8041_();

            CrusherServant crusher = ModEntityType.CRUSHER_SERVANT.get().m_20615_(level);
            ((IOwned) crusher).setTrueOwner(player);
            prepareNear(level, crusher, pos);
            CrusherServant.ForgeArmorGoal<CrusherServant> forge =
                    new CrusherServant.ForgeArmorGoal<>(crusher);
            BlockPos crusherFound = forge.findCraftTable();
            LOG.info("[chesttest] workstation {} crusher craft expected={} found={} compat={}",
                    label, anvil, crusherFound, WorkstationCompat.isCraftTable(level, pos, level.m_8055_(pos), crusher));
            forge.m_8041_();
        } catch (Throwable t) {
            LOG.error("[chesttest] workstation " + label + " ERROR", t);
        }
    }

    private static void prepareNear(ServerLevel level, Mob mob, BlockPos pos) {
        mob.m_6034_(pos.m_123341_() + 0.5, pos.m_123342_() + 1.0, pos.m_123343_() + 0.5);
        mob.m_21530_();
    }

    private static void runSmelt(Object goal, ServerLevel level) {
        try {
            java.lang.reflect.Method start = goal.getClass().getMethod("m_8056_");
            java.lang.reflect.Method tick = goal.getClass().getMethod("m_8037_");
            start.invoke(goal);
            for (int i = 0; i < 105; ++i) {
                tick.invoke(goal);
            }
            goal.getClass().getMethod("m_8041_").invoke(goal);
        } catch (Throwable t) {
            LOG.error("[chesttest] runSmelt ERROR", t);
        }
    }

    private static void verifyOminous(ServerLevel level, ServerPlayer player, Block sophChest, Item upgrade) {
        try {
            BlockPos pos = player.m_20183_().m_7918_(16, 0, 4);
            IItemHandler handler = placeSophChest(level, pos, sophChest, upgrade);
            if (handler == null) {
                return;
            }
            set(handler, 0, item("minecraft", "raw_iron"), 70);

            Class<?> storage = Class.forName("com.qiuyue.goetyominous.common.explore.ExpeditionLootStorage");
            java.lang.reflect.Method hasRoom = storage.getMethod("hasRoom",
                    net.minecraft.world.level.Level.class, BlockPos.class, java.util.List.class);
            boolean room = (Boolean) hasRoom.invoke(null, level, pos,
                    java.util.List.of(new ItemStack(item("minecraft", "diamond"), 1)));
            LOG.info("[chesttest] ominous expedition hasRoom={}", room);

            net.minecraft.world.entity.EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(
                    new ResourceLocation("goetyominous", "piglin_forger"));
            Object piglin = type == null ? null : type.m_20615_(level);
            if (piglin == null) {
                LOG.info("[chesttest] ominous piglin_forger entity missing");
                return;
            }
            ((IOwned) piglin).setTrueOwner(player);
            ((Mob) piglin).m_6034_(pos.m_123341_() + 0.5, pos.m_123342_() + 1.0, pos.m_123343_() + 0.5);
            bindViaWaystone(level, player, pos, piglin, pos, "ominous");

            Class<?> forger = Class.forName("com.qiuyue.goetyominous.common.entities.ally.mobs.PiglinForgerServant");
            Class<?> oreGoalClass = Class.forName(
                    "com.qiuyue.goetyominous.common.entities.ally.mobs.PiglinForgerServant$LootOreGoal");
            Object oreGoal = oreGoalClass.getConstructor(forger).newInstance(piglin);
            Container oreChest = (Container) oreGoalClass.getMethod("getChest",
                    net.minecraft.world.level.LevelReader.class, BlockPos.class).invoke(oreGoal, level, pos);
            LOG.info("[chesttest] ominous ore getChest={} before={}", oreChest != null, describe(handler));
            if (oreChest != null) {
                oreGoalClass.getMethod("chestInteract", Container.class).invoke(oreGoal, oreChest);
                LOG.info("[chesttest] ominous ore after chest={} | piglin={}", describe(handler), inv(piglin));
            }

            set(handler, 1, ModItems.REPAIR_PUTTY.get(), 70);
            Class<?> puttyGoalClass = Class.forName(
                    "com.qiuyue.goetyominous.common.entities.ally.mobs.PiglinForgerServant$LootPuttyGoal");
            Object puttyGoal = puttyGoalClass.getConstructor(forger).newInstance(piglin);
            Container puttyChest = (Container) puttyGoalClass.getMethod("getChest",
                    net.minecraft.world.level.LevelReader.class, BlockPos.class).invoke(puttyGoal, level, pos);
            if (puttyChest != null) {
                puttyGoalClass.getMethod("chestInteract", Container.class).invoke(puttyGoal, puttyChest);
                LOG.info("[chesttest] ominous putty after chest={} | piglin={}", describe(handler), inv(piglin));
            }

            Object goal = Class.forName("com.qiuyue.goetyominous.common.entities.ally.mobs.PiglinForgerServant$LootOreGoal")
                    .getConstructor(forger).newInstance(piglin);
            LOG.info("[chesttest] ominous ore canUse={}", goal.getClass().getMethod("m_8036_").invoke(goal));
        } catch (Throwable t) {
            LOG.error("[chesttest] ominous ERROR", t);
        }
    }

    private static void bindViaWaystone(ServerLevel level, ServerPlayer player, BlockPos pos,
                                         Object servant, BlockPos ignoredPos, String label) {
        ItemStack oldHand = player.m_21205_();
        try {
            ItemStack waystone = new ItemStack(ModItems.WAYSTONE.get());
            waystone.m_41784_().m_128365_("Pos", NbtUtils.m_129224_(pos));
            waystone.m_41784_().m_128359_("Dimension", level.m_46472_().m_135782_().toString());
            player.m_21008_(InteractionHand.MAIN_HAND, waystone);
            Object result;
            try {
                java.lang.reflect.Method interact = Mob.class.getDeclaredMethod("m_6071_",
                        net.minecraft.world.entity.player.Player.class, InteractionHand.class);
                interact.setAccessible(true);
                result = interact.invoke(servant, player, InteractionHand.MAIN_HAND);
            } finally {
                player.m_21008_(InteractionHand.MAIN_HAND, oldHand);
            }
            java.lang.reflect.Method getChestPos = servant.getClass().getMethod("getChestPos");
            Object chestPos = getChestPos.invoke(servant);
            boolean link = (Boolean) servant.getClass().getMethod("hasUsableChestLink").invoke(servant);
            LOG.info("[chesttest] {} bind result={} chestPos={}", label, result, chestPos);
            LOG.info("[chesttest] {} link={}", label, link);
        } catch (Throwable t) {
            LOG.error("[chesttest] " + label + " bind ERROR", t);
        }
    }

    private static void runBaseline(ServerLevel level, ServerPlayer player, BlockPos pos, String prefix) {
        PillagerServant foodServant = ModEntityType.PILLAGER_SERVANT.get().m_20615_(level);
        execute(level, player, pos, foodServant, new IllagerLootFoodChestGoal<>(foodServant), prefix + " food");

        PillagerServant itemServant = ModEntityType.PILLAGER_SERVANT.get().m_20615_(level);
        execute(level, player, pos, itemServant, new IllagerLootItemsChestGoal<>(itemServant), prefix + " charm");

        ImperialGuardServant guard = ModEntityType.IMPERIAL_GUARD_SERVANT.get().m_20615_(level);
        execute(level, player, pos, guard, new IllagerLootItemsChestGoal<>(guard), prefix + " iron");

        Prisoner prisoner = ModEntityType.PRISONER.get().m_20615_(level);
        execute(level, player, pos, prisoner, new Prisoner.PrisonerGetPickChestGoal<>(prisoner), prefix + " pickaxe");
    }

    private static void bindAndCanUse(ServerLevel level, ServerPlayer player, BlockPos pos, String prefix,
                                      boolean special) {
        PillagerServant foodServant = ModEntityType.PILLAGER_SERVANT.get().m_20615_(level);
        bindViaWaystone(level, player, pos, foodServant, new IllagerLootFoodChestGoal<>(foodServant),
                prefix + " bind food");

        PillagerServant charmServant = ModEntityType.PILLAGER_SERVANT.get().m_20615_(level);
        bindViaWaystone(level, player, pos, charmServant, new IllagerLootItemsChestGoal<>(charmServant),
                prefix + " bind charm");

        ImperialGuardServant guard = ModEntityType.IMPERIAL_GUARD_SERVANT.get().m_20615_(level);
        bindViaWaystone(level, player, pos, guard, new IllagerLootItemsChestGoal<>(guard),
                prefix + " bind iron");

        Prisoner prisoner = ModEntityType.PRISONER.get().m_20615_(level);
        bindViaWaystone(level, player, pos, prisoner, new Prisoner.PrisonerGetPickChestGoal<>(prisoner),
                prefix + " bind pickaxe");

        if (!special) {
            return;
        }
        CrusherServant crusherSaddle = ModEntityType.CRUSHER_SERVANT.get().m_20615_(level);
        bindViaWaystone(level, player, pos, crusherSaddle, new CrusherServant.LootSaddleGoal<>(crusherSaddle),
                prefix + " bind saddle");
        CrusherServant crusherPutty = ModEntityType.CRUSHER_SERVANT.get().m_20615_(level);
        bindViaWaystone(level, player, pos, crusherPutty, new CrusherServant.LootPuttyGoal<>(crusherPutty),
                prefix + " bind putty");
        CrusherServant crusherOre = ModEntityType.CRUSHER_SERVANT.get().m_20615_(level);
        bindViaWaystone(level, player, pos, crusherOre, new CrusherServant.LootOreGoal<>(crusherOre),
                prefix + " bind ore");
        VindicatorChefServant chef = ModEntityType.VINDICATOR_CHEF_SERVANT.get().m_20615_(level);
        bindViaWaystone(level, player, pos, chef, new VindicatorChefServant.LootUncookedFoodGoal<>(chef),
                prefix + " bind uncooked");
    }

    private static void bindViaWaystone(ServerLevel level, ServerPlayer player, BlockPos pos, Object servant,
                                         IllagerChestGoal<?> goal, String label) {
        ItemStack oldHand = player.m_21205_();
        try {
            ((IOwned) servant).setTrueOwner(player);
            ((Mob) servant).m_6034_(pos.m_123341_() + 0.5, pos.m_123342_() + 1.0, pos.m_123343_() + 0.5);
            ItemStack waystone = new ItemStack(ModItems.WAYSTONE.get());
            waystone.m_41784_().m_128365_("Pos", NbtUtils.m_129224_(pos));
            waystone.m_41784_().m_128359_("Dimension", level.m_46472_().m_135782_().toString());
            player.m_21008_(InteractionHand.MAIN_HAND, waystone);
            Object result;
            try {
                java.lang.reflect.Method interact = Mob.class.getDeclaredMethod("m_6071_",
                        net.minecraft.world.entity.player.Player.class, InteractionHand.class);
                interact.setAccessible(true);
                result = interact.invoke(servant, player, InteractionHand.MAIN_HAND);
            } finally {
                player.m_21008_(InteractionHand.MAIN_HAND, oldHand);
            }
            ILooter looter = (ILooter) servant;
            boolean canUse = goal.m_8036_();
            LOG.info("[chesttest] {} bind result={} chestPos={} dump={} canUse={}", label, result,
                    looter.getChestPos(), looter.getDumpChestPos(), canUse);
        } catch (Throwable t) {
            LOG.error("[chesttest] " + label + " bind ERROR", t);
        }
    }

    private static void runUpgradedScenarios(ServerLevel level, ServerPlayer player, BlockPos pos, IItemHandler handler) {
        PillagerServant foodServant = ModEntityType.PILLAGER_SERVANT.get().m_20615_(level);
        execute(level, player, pos, foodServant, new IllagerLootFoodChestGoal<>(foodServant), "upgraded food");

        PillagerServant charmServant = ModEntityType.PILLAGER_SERVANT.get().m_20615_(level);
        execute(level, player, pos, charmServant, new IllagerLootItemsChestGoal<>(charmServant), "upgraded charm");

        ImperialGuardServant guard = ModEntityType.IMPERIAL_GUARD_SERVANT.get().m_20615_(level);
        execute(level, player, pos, guard, new IllagerLootItemsChestGoal<>(guard), "upgraded iron");

        CrusherServant crusherSaddle = ModEntityType.CRUSHER_SERVANT.get().m_20615_(level);
        execute(level, player, pos, crusherSaddle, new CrusherServant.LootSaddleGoal<>(crusherSaddle),
                "upgraded saddle");

        CrusherServant crusherPutty = ModEntityType.CRUSHER_SERVANT.get().m_20615_(level);
        execute(level, player, pos, crusherPutty, new CrusherServant.LootPuttyGoal<>(crusherPutty),
                "upgraded putty");

        CrusherServant crusherOre = ModEntityType.CRUSHER_SERVANT.get().m_20615_(level);
        execute(level, player, pos, crusherOre, new CrusherServant.LootOreGoal<>(crusherOre),
                "upgraded ore");

        VindicatorChefServant chef = ModEntityType.VINDICATOR_CHEF_SERVANT.get().m_20615_(level);
        execute(level, player, pos, chef, new VindicatorChefServant.LootUncookedFoodGoal<>(chef),
                "upgraded uncooked");

        set(handler, 7, item("minecraft", "iron_pickaxe"), 70);
        Prisoner prisoner = ModEntityType.PRISONER.get().m_20615_(level);
        execute(level, player, pos, prisoner, new Prisoner.PrisonerGetPickChestGoal<>(prisoner),
                "upgraded pickaxe");
        LOG.info("[chesttest] upgraded pickaxe mainhand={} expected=1 chestSlot7={} expected=69",
                prisoner.m_21205_().m_41613_(), handler.getStackInSlot(7).m_41613_());

        LOG.info("[chesttest] upgraded chest after all={}", describe(handler));

        set(handler, 8, item("minecraft", "iron_pickaxe"), 1);
        set(handler, 9, item("minecraft", "torch"), 20);
        ExcavatorServant excavator = ModEntityType.EXCAVATOR_SERVANT.get().m_20615_(level);
        ((IOwned) excavator).setTrueOwner(player);
        Container excavatorContainer = ExcavatorServant.getContainer(level, pos);
        boolean tookPickaxe = excavatorContainer != null && excavator.takePickaxeFrom(excavatorContainer);
        if (excavatorContainer != null) {
            excavator.restockTorches(excavatorContainer);
        }
        LOG.info("[chesttest] excavator container={} tookPickaxe={} mainhand={} torches={} chest={}",
                excavatorContainer != null, tookPickaxe, excavator.m_21205_().m_41778_(),
                excavator.countTorches(), describe(handler));

        MudGolem mudGolem = ModEntityType.MUD_GOLEM.get().m_20615_(level);
        Container golemContainer = mudGolem.getContainerAt(pos);
        LOG.info("[chesttest] mudgolem container={}", golemContainer != null);

        // Crusher loop guard: with one free inventory slot the chest probe
        // (64 raw iron) still fits in inventory.canAddItem, but the Crusher
        // needs to keep one empty slot for smelted output. hasAnythingToTake
        // must mirror chestInteract's reserve and stop the goal from looping.
        try {
            clearHandler(handler);
            Item rawIron = item("minecraft", "raw_iron");
            set(handler, 0, rawIron, 64);
            CrusherServant loopCrusher = ModEntityType.CRUSHER_SERVANT.get().m_20615_(level);
            ((IOwned) loopCrusher).setTrueOwner(player);
            loopCrusher.getClass().getMethod("setChestPos", BlockPos.class).invoke(loopCrusher, pos);
            loopCrusher.getClass().getMethod("setChestDim", String.class)
                    .invoke(loopCrusher, level.m_46472_().m_135782_().toString());
            CrusherServant.LootOreGoal<CrusherServant> loopGoal =
                    new CrusherServant.LootOreGoal<>(loopCrusher);
            fillInv(loopCrusher, item("minecraft", "iron_ingot"), 1);
            LOG.info("[chesttest] crusher loop one-empty hasAnything={} expected=false",
                    loopGoal.hasAnythingToTake(level));
            fillInv(loopCrusher, item("minecraft", "iron_ingot"), 2);
            LOG.info("[chesttest] crusher loop two-empty hasAnything={} expected=true",
                    loopGoal.hasAnythingToTake(level));
        } catch (Throwable t) {
            LOG.error("[chesttest] crusher loop guard ERROR", t);
        }
    }

    private static void runPutScenarios(ServerLevel level, ServerPlayer player, BlockPos pos, IItemHandler handler) {
        Item ingot = item("minecraft", "iron_ingot");
        if (ingot == null) {
            return;
        }

        fillAll(handler, ingot, 64);
        PillagerServant lootPillager = ModEntityType.PILLAGER_SERVANT.get().m_20615_(level);
        setInv(lootPillager, ingot, 0, 64);
        IllagerPutLootChestGoal<PillagerServant> putLoot = new IllagerPutLootChestGoal<>(lootPillager);
        LOG.info("[chesttest] putlot isFull={} expected=false", putLoot.isFull(new ItemStack(ingot), level, pos));
        execute(level, player, pos, lootPillager, putLoot, "putlot");
        LOG.info("[chesttest] putlot slot0={} expected=128 servant0={} expected=0",
                handler.getStackInSlot(0).m_41613_(), invCount(lootPillager, 0));

        Item food = item("minecraft", "cooked_beef");
        if (food != null) {
            fillAll(handler, food, 64);
            PillagerServant foodPillager = ModEntityType.PILLAGER_SERVANT.get().m_20615_(level);
            setInv(foodPillager, food, 0, 64);
            IllagerPutFoodChestGoal<PillagerServant> putFood = new IllagerPutFoodChestGoal<>(foodPillager);
            LOG.info("[chesttest] putfood isFull={} expected=false", putFood.isFull(new ItemStack(food), level, pos));
            execute(level, player, pos, foodPillager, putFood, "putfood");
            LOG.info("[chesttest] putfood slot0={} expected=104 servant0={} expected=24",
                    handler.getStackInSlot(0).m_41613_(), invCount(foodPillager, 0));
        }

        fillAll(handler, ingot, 64);
        Prisoner prisoner = ModEntityType.PRISONER.get().m_20615_(level);
        setInv(prisoner, ingot, 0, 64);
        Prisoner.PrisonerPutLootChestGoal<Prisoner> putPrisoner = new Prisoner.PrisonerPutLootChestGoal<>(prisoner);
        LOG.info("[chesttest] putprisoner isFull={} expected=false",
                putPrisoner.isFull(new ItemStack(ingot), level, pos));
        execute(level, player, pos, prisoner, putPrisoner, "putprisoner");
        LOG.info("[chesttest] putprisoner slot0={} expected=128 servant0={} expected=0",
                handler.getStackInSlot(0).m_41613_(), invCount(prisoner, 0));

        fillAll(handler, ingot, 64);
        CrusherServant crusher = ModEntityType.CRUSHER_SERVANT.get().m_20615_(level);
        setInv(crusher, ingot, 0, 64);
        CrusherServant.StoreSmeltedGoal<CrusherServant> putSmelted = new CrusherServant.StoreSmeltedGoal<>(crusher);
        LOG.info("[chesttest] putsmelted isFull={} expected=false",
                putSmelted.isFull(new ItemStack(ingot), level, pos));
        execute(level, player, pos, crusher, putSmelted, "putsmelted");
        LOG.info("[chesttest] putsmelted slot0={} expected=128 servant0={} expected=0",
                handler.getStackInSlot(0).m_41613_(), invCount(crusher, 0));

        fillAll(handler, ingot, 64);
        MudGolem golem = ModEntityType.MUD_GOLEM.get().m_20615_(level);
        setInv(golem, ingot, 0, 64);
        MudGolem.GolemPutLootChestGoal<MudGolem> putGolem = new MudGolem.GolemPutLootChestGoal<>(golem);
        LOG.info("[chesttest] putgolem isFull={} expected=false",
                putGolem.isFull(new ItemStack(ingot), level, pos));
        execute(level, player, pos, golem, putGolem, "putgolem");
        LOG.info("[chesttest] putgolem slot0={} expected=128 servant0={} expected=0",
                handler.getStackInSlot(0).m_41613_(), invCount(golem, 0));
    }

    private static void fillAll(IItemHandler handler, Item item, int count) {
        for (int i = 0; i < handler.getSlots(); ++i) {
            set(handler, i, item, count);
        }
    }

    private static void setInv(Object servant, Item item, int slot, int count) {
        try {
            SimpleContainer container = (SimpleContainer) servant.getClass().getMethod("m_35311_").invoke(servant);
            for (int i = 0; i < container.m_6643_(); ++i) {
                container.m_6836_(i, ItemStack.f_41583_);
            }
            if (slot >= 0 && slot < container.m_6643_()) {
                container.m_6836_(slot, new ItemStack(item, count));
            }
            container.m_6596_();
        } catch (Throwable t) {
            LOG.error("[chesttest] setInv ERROR", t);
        }
    }

    private static int invCount(Object servant, int slot) {
        try {
            SimpleContainer container = (SimpleContainer) servant.getClass().getMethod("m_35311_").invoke(servant);
            return container.m_8020_(slot).m_41613_();
        } catch (Throwable t) {
            return -1;
        }
    }

    private static void fillInv(Object servant, Item item, int emptySlots) {
        try {
            SimpleContainer container = (SimpleContainer) servant.getClass().getMethod("m_35311_").invoke(servant);
            int keep = Math.max(0, emptySlots);
            for (int i = 0; i < container.m_6643_(); ++i) {
                boolean empty = i >= container.m_6643_() - keep;
                container.m_6836_(i, empty ? ItemStack.f_41583_ : new ItemStack(item, 64));
            }
            container.m_6596_();
        } catch (Throwable t) {
            LOG.error("[chesttest] fillInv ERROR", t);
        }
    }

    private static void clearHandler(IItemHandler handler) {
        for (int i = 0; i < handler.getSlots(); ++i) {
            if (handler instanceof IItemHandlerModifiable modifiable) {
                modifiable.setStackInSlot(i, ItemStack.f_41583_);
            }
        }
    }

    private static void execute(ServerLevel level, ServerPlayer player, BlockPos pos,
                                Object servant, IllagerChestGoal<?> goal, String label) {
        try {
            ((IOwned) servant).setTrueOwner(player);
            servant.getClass().getMethod("setChestPos", BlockPos.class).invoke(servant, pos);
            servant.getClass().getMethod("setChestDim", String.class)
                    .invoke(servant, level.m_46472_().m_135782_().toString());
            Container container = goal.getChest(level, pos);
            LOG.info("[chesttest] {} getChest={} type={}", label, container != null,
                    container == null ? "null" : container.getClass().getName());
            if (container == null) {
                return;
            }
            String before = describe(container);
            goal.chestInteract(container);
            LOG.info("[chesttest] {} before={} | after={} | servant={}",
                    label, before, describe(container), inv(servant));
        } catch (Throwable t) {
            LOG.error("[chesttest] " + label + " ERROR", t);
        }
    }

    private static IItemHandler placeSophChest(ServerLevel level, BlockPos pos, Block block, Item upgrade) {
        try {
            level.m_7731_(pos, block.m_49966_(), 3);
            BlockEntity be = level.m_7702_(pos);
            if (be == null) {
                LOG.error("[chesttest] no block entity at {}", pos);
                return null;
            }
            if (upgrade != null) {
                Object wrapper = be.getClass().getMethod("getStorageWrapper").invoke(be);
                Object upgradeHandler = wrapper.getClass().getMethod("getUpgradeHandler").invoke(wrapper);
                if (upgradeHandler instanceof IItemHandlerModifiable modifiable) {
                    modifiable.setStackInSlot(0, new ItemStack(upgrade));
                }
            }
            IItemHandler handler = ChestCompat.getItemHandler(be);
            LOG.info("[chesttest] placed soph chest be={} handler={}", be.getClass().getName(),
                    handler == null ? "null" : handler.getClass().getName());
            return handler;
        } catch (Throwable t) {
            LOG.error("[chesttest] placeSophChest ERROR", t);
            return null;
        }
    }

    private static void set(IItemHandler handler, int slot, Item item, int count) {
        if (handler instanceof IItemHandlerModifiable modifiable) {
            modifiable.setStackInSlot(slot, new ItemStack(item, count));
        }
    }

    private static String describe(Container container) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < container.m_6643_(); ++i) {
            ItemStack stack = container.m_8020_(i);
            if (!stack.m_41619_()) {
                sb.append(i).append(':').append(stack.m_41778_()).append('x').append(stack.m_41613_()).append(", ");
            }
        }
        return sb.toString();
    }

    private static String describe(IItemHandler handler) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < handler.getSlots(); ++i) {
            ItemStack stack = handler.getStackInSlot(i);
            if (!stack.m_41619_()) {
                sb.append(i).append(':').append(stack.m_41778_()).append('x').append(stack.m_41613_())
                        .append("(limit=").append(handler.getSlotLimit(i)).append("), ");
            }
        }
        return sb.toString();
    }

    private static String inv(Object servant) throws Exception {
        SimpleContainer container = (SimpleContainer) servant.getClass().getMethod("m_35311_").invoke(servant);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < container.m_6643_(); ++i) {
            ItemStack stack = container.m_8020_(i);
            if (!stack.m_41619_()) {
                sb.append(i).append(':').append(stack.m_41778_()).append('x').append(stack.m_41613_()).append(", ");
            }
        }
        return sb.toString();
    }

    private static Block block(String namespace, String path) {
        return ForgeRegistries.BLOCKS.getValue(new ResourceLocation(namespace, path));
    }

    private static Item item(String namespace, String path) {
        return ForgeRegistries.ITEMS.getValue(new ResourceLocation(namespace, path));
    }
}
