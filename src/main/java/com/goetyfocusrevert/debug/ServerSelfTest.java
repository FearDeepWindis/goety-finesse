package com.goetyfocusrevert.debug;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.Polarice3.Goety.utils.TotemFinder;
import com.Polarice3.Goety.utils.BlockFinder;
import com.goetyfocusrevert.menu.WandBagMenu;
import com.goetyfocusrevert.network.C2SOpenWandBag;
import com.goetyfocusrevert.util.WandBagStore;
import com.goetyfocusrevert.util.WandFinder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 只在启动参数带 -Dgoetyfocusrevert.selftest=1 时生效：进入世界 200 tick 后
 * 自动跑一次「Z 键互换」并把前后状态写进日志，用来在没有人工操作的情况下取证。
 */
@Mod.EventBusSubscriber(modid = com.goetyfocusrevert.GoetyFocusRevert.MODID)
public final class ServerSelfTest {

    private static final Logger LOG = LogManager.getLogger("goetyfocusrevert-selftest");

    private static int ticks = 0;
    private static boolean done = false;
    private static int teleportTicks = 0;
    private static boolean teleportMoved = false;
    private static boolean teleportDone = false;

    private ServerSelfTest() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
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

        // 传送卡顿自测：-Dgoetyfocusrevert.teletest=1
        if (System.getProperty("goetyfocusrevert.teletest") != null && !teleportDone) {
            runTeleportTest(players.get(0));
            return;
        }

        if (done) {
            return;
        }
        if (System.getProperty("goetyfocusrevert.selftest") == null) {
            return;
        }

        ticks++;
        if (ticks < 200) {
            return;
        }
        done = true;

        ServerPlayer player = players.get(0);
        Inventory inventory = player.m_150109_();

        LOG.info("[selftest] player={} selected={}", player.m_7755_().getString(), inventory.f_35977_);
        for (int i = 0; i < inventory.f_35974_.size(); i++) {
            ItemStack stack = inventory.m_8020_(i);
            if (!stack.m_41619_()) {
                LOG.info("[selftest]   slot {} = {} x{} (wand={}, focus={})", i,
                        stack.m_41778_(), stack.m_41613_(),
                        stack.m_41720_() instanceof IWand, stack.m_41720_() instanceof IFocus);
            }
        }

        ItemStack wand = WandFinder.find(player, inventory.f_35977_);
        if (wand.m_41619_()) {
            // 测试存档里不一定有魔杖：只在 -Dgoetyfocusrevert.selftest 时用 /give 塞一把。
            grant(player, "goety:necro_staff");
            wand = WandFinder.find(player, inventory.f_35977_);
        }
        if (hasNoFocus(inventory)) {
            grant(player, "goety:illusion_focus");
        }
        if (findBag(inventory).m_41619_()) {
            grant(player, "goety:focus_bag");
        }
        if (wand.m_41619_()) {
            LOG.info("[selftest] ABORT: no wand in inventory, cannot exercise the Z bag feature");
            return;
        }

        // 1) 确保手里拿着魔杖（Z 界面要求手持魔杖）
        int wandSlot = indexOfWand(inventory);
        if (wandSlot < 0) {
            grant(player, "goety:necro_staff");
            wandSlot = indexOfWand(inventory);
        }
        if (wandSlot < 0) {
            LOG.info("[selftest] ABORT: no wand in inventory");
            return;
        }
        if (wandSlot != inventory.f_35977_) {
            ItemStack selectedStack = inventory.m_8020_(inventory.f_35977_);
            inventory.m_6836_(inventory.f_35977_, inventory.m_8020_(wandSlot));
            inventory.m_6836_(wandSlot, selectedStack);
            inventory.m_6596_();
        }
        ItemStack heldWand = inventory.m_8020_(inventory.f_35977_);
        LOG.info("[selftest] heldWand={} wandHasBagBefore={} bagInInv={}",
                WandFinder.describe(heldWand), !WandBagStore.getBag(heldWand).m_41619_(),
                WandFinder.describe(findBag(inventory)));

        // 2) Z：打开手里魔杖的「储存聚晶包」界面
        long t0 = System.currentTimeMillis();
        C2SOpenWandBag.handle(player);
        long t1 = System.currentTimeMillis();
        LOG.info("[selftest] Z(open) took={}ms menu={} containerId={}",
                t1 - t0,
                player.f_36096_ == null ? "<null>" : player.f_36096_.getClass().getSimpleName(),
                player.f_36096_ == null ? -1 : player.f_36096_.f_38840_);
        if (!(player.f_36096_ instanceof WandBagMenu menu)) {
            LOG.info("[selftest] ABORT: Z did not open WandBagMenu");
            return;
        }

        // 3) 把背包里的聚晶包放进界面的槽位 → 应写入魔杖 NBT
        int bagSlot = indexOfBag(inventory);
        if (bagSlot >= 0) {
            ItemStack toStore = inventory.m_8020_(bagSlot).m_41777_();
            toStore.m_41764_(1);
            inventory.m_6836_(bagSlot, ItemStack.f_41583_);
            inventory.m_6596_();
            menu.setBagSlot(toStore);
        }
        LOG.info("[selftest] after put: slot0={} wandHasBag={} storedBag={}",
                WandFinder.describe(menu.getBagSlot()), !WandBagStore.getBag(heldWand).m_41619_(),
                WandFinder.describe(WandBagStore.getBag(heldWand)));

        // 4) 优先查找：手里魔杖的包成为 TotemFinder.findBag 的结果
        ItemStack stored = WandBagStore.findBagInWand(player);
        ItemStack viaTotem = TotemFinder.findBag(player);
        LOG.info("[selftest] priority: findBagInWand={} TotemFinder.findBag={}",
                WandFinder.describe(stored), WandFinder.describe(viaTotem));
        if (!stored.m_41619_()) {
            FocusBagItemHandler storedHandler = FocusBagItemHandler.get(stored);
            int focusSlot = indexOfFocus(inventory);
            if (focusSlot >= 0) {
                storedHandler.setStackInSlot(1, inventory.m_8020_(focusSlot).m_41777_());
                WandBagStore.saveBack(player, stored);
                ItemStack reread = WandBagStore.findBagInWand(player);
                LOG.info("[selftest] saveBack reread slot1={}",
                        FocusBagItemHandler.get(reread).getStackInSlot(1).m_41778_());
            }
        }

        // 5) 从界面槽位取出聚晶包 → 魔杖里应清空
        ItemStack taken = menu.getBagSlot();
        menu.setBagSlot(ItemStack.f_41583_);
        LOG.info("[selftest] after take out: slot0={} wandHasBag={} taken={}",
                WandFinder.describe(menu.getBagSlot()), !WandBagStore.getBag(heldWand).m_41619_(),
                WandFinder.describe(taken));
        player.m_6915_();
    }

    private static ItemStack findBag(Inventory inventory) {
        for (int i = 0; i < inventory.f_35974_.size(); i++) {
            ItemStack stack = inventory.m_8020_(i);
            if (!stack.m_41619_() && stack.m_41720_() instanceof com.Polarice3.Goety.common.items.magic.FocusBag) {
                return stack;
            }
        }
        return ItemStack.f_41583_;
    }

    private static int indexOfBag(Inventory inventory) {
        for (int i = 0; i < inventory.f_35974_.size(); i++) {
            ItemStack stack = inventory.m_8020_(i);
            if (!stack.m_41619_() && stack.m_41720_() instanceof com.Polarice3.Goety.common.items.magic.FocusBag) {
                return i;
            }
        }
        return -1;
    }

    private static int indexOfWand(Inventory inventory) {
        for (int i = 0; i < inventory.f_35974_.size(); i++) {
            ItemStack stack = inventory.m_8020_(i);
            if (!stack.m_41619_() && stack.m_41720_() instanceof IWand) {
                return i;
            }
        }
        return -1;
    }

    private static void runTeleportTest(ServerPlayer player) {
        teleportTicks++;
        if (!teleportMoved) {
            if (teleportTicks < 60) {
                return;
            }
            teleportMoved = true;
            double nx = player.m_20185_() + 2048.0;
            double nz = player.m_20189_() + 2048.0;
            // 旧版误用 AABB.move(target) 会把盒子移到「当前位置 + 目标坐标」，y 约为 2*玩家 y；
            // 玩家在 y=-59 时这个盒子落到世界最低高度(-64)以下，Level.getBlockState 直接返回空不会读区块，
            // 所以必须把玩家抬到 y=150，保证 2*y=300 落在 0..320 的高度范围内。
            double ny = 150.0;
            player.m_6021_(nx, ny, nz);
            ServerLevel level = (ServerLevel) player.m_9236_();
            level.m_7726_().m_8385_(player);
            LOG.info("[teletest] moved player to ({}, {}, {}) and requested chunk load", nx, ny, nz);
            return;
        }
        if (teleportTicks < 100) {
            return;
        }
        teleportDone = true;
        executeTeleportProbe(player);
    }

    private static int chunkOf(double coord) {
        return Math.floorDiv((int) Math.floor(coord), 16);
    }

    private static boolean anyChunkLoaded(ServerLevel level, int cx0, int cx1, int cz0, int cz1) {
        for (int cx = cx0; cx <= cx1; cx++) {
            for (int cz = cz0; cz <= cz1; cz++) {
                if (level.m_7726_().m_5563_(cx, cz)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void executeTeleportProbe(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        BlockPos ppos = player.m_20183_();
        // 旧版 AABB.move(target) 的错误位置：实体坐标 + 目标坐标，约 2 倍玩家坐标；
        // 目标候选点在半径 5 以内，所以把查询范围向四周放宽 8 格（约 1~2 个区块）。
        double baseX = player.m_20185_() + ppos.m_123341_();
        double baseZ = player.m_20189_() + ppos.m_123343_();
        int cx0 = chunkOf(baseX - 8.0);
        int cx1 = chunkOf(baseX + 8.0);
        int cz0 = chunkOf(baseZ - 8.0);
        int cz1 = chunkOf(baseZ + 8.0);
        boolean before = anyChunkLoaded(level, cx0, cx1, cz0, cz1);

        // 1) 召集/军团聚晶的路径：BlockFinder.SummonRadius
        long t0 = System.nanoTime();
        BlockPos r1 = BlockFinder.SummonRadius(ppos, player, level);
        long ms1 = (System.nanoTime() - t0) / 1_000_000L;
        boolean after1 = anyChunkLoaded(level, cx0, cx1, cz0, cz1);
        LOG.info("[teletest] SummonRadius: {} ms | wrong-AABB chunks x{}..{} z{}..{} loaded {} -> {} | result {}",
                ms1, cx0, cx1, cz0, cz1, before, after1, r1);

        // 2) 瞬闪聚晶的路径：BlockFinder.SummonPosition(Level, Entity, Vec3)
        long t1 = System.nanoTime();
        Vec3 v = new Vec3(ppos.m_123341_() + 8.0, ppos.m_123342_(), ppos.m_123343_() + 8.0);
        Vec3 r2 = BlockFinder.SummonPosition(level, player, v);
        long ms2 = (System.nanoTime() - t1) / 1_000_000L;
        boolean after2 = anyChunkLoaded(level, cx0, cx1, cz0, cz1);
        LOG.info("[teletest] SummonPosition(Vec3): {} ms | wrong-AABB chunks x{}..{} z{}..{} loaded {} -> {} | result {}",
                ms2, cx0, cx1, cz0, cz1, after1, after2, r2);

        // 3) 对照组：故意按旧版写法（AABB.move 当“设置到”用）算一次，证明原版误用确实会加载远处区块
        AABB wrong = player.m_20191_().m_82338_(ppos);
        long t2 = System.nanoTime();
        boolean ok = level.m_45756_(player, wrong);
        long ms3 = (System.nanoTime() - t2) / 1_000_000L;
        boolean after3 = anyChunkLoaded(level, cx0, cx1, cz0, cz1);
        int ctrlX = chunkOf(wrong.f_82291_);
        int ctrlZ = chunkOf(wrong.f_82293_);
        LOG.info("[teletest] CONTROL wrong AABB (old Goety behaviour): {} ms | wrong-AABB chunks x{}..{} z{}..{} loaded {} -> {} | noCollision={} | size=({}x{}x{})",
                ms3, cx0, cx1, cz0, cz1, after2, after3, ok,
                wrong.f_82291_ - wrong.f_82288_, wrong.f_82292_ - wrong.f_82289_, wrong.f_82293_ - wrong.f_82290_);
        LOG.info("[teletest] CONTROL box y=[{},{}] playerY={} → 2*y in build height? chunk of max corner ({},{})",
                wrong.f_82289_, wrong.f_82292_, player.m_20186_(), ctrlX, ctrlZ);

        // 4) 对照组 B：完整复刻旧版 Goety 的 SummonRadius 写法（含原来的 AABB.move 误用）。
        //    noCollision 走 BlockCollisions → Level.getChunkForCollisions(不加载区块)，所以不卡；
        //    真正的加载来自 containsAnyLiquid(AABB) → Level.getFluidState → Level.getChunk(加载区块)。
        long t3 = System.nanoTime();
        BlockPos oldR1 = simulateOldSummonRadius(ppos, player, level);
        long ms4 = (System.nanoTime() - t3) / 1_000_000L;
        boolean after4 = anyChunkLoaded(level, cx0, cx1, cz0, cz1);
        LOG.info("[teletest] CONTROL old SummonRadius (AABB.move misuse, unchanged Goety code): {} ms | wrong-AABB chunks loaded {} -> {} | result {}",
                ms4, after3, after4, oldR1);

        // 5) 对照组 C：旧版 SummonPosition(Level, Entity, Vec3)（瞬闪走的路径）的 AABB.move 误用
        long t4 = System.nanoTime();
        Vec3 oldR2 = simulateOldSummonPositionVec(level, player, v);
        long ms5 = (System.nanoTime() - t4) / 1_000_000L;
        boolean after5 = anyChunkLoaded(level, cx0, cx1, cz0, cz1);
        LOG.info("[teletest] CONTROL old SummonPosition(Vec3) (AABB.move misuse, unchanged Goety code): {} ms | wrong-AABB chunks loaded {} -> {} | result {}",
                ms5, after4, after5, oldR2);
    }

    /** 逐行复刻旧版 BlockFinder.SummonRadius(BlockPos, Entity, Level, int, int) 的随机放置循环。 */
    private static BlockPos simulateOldSummonRadius(BlockPos blockPos, ServerPlayer entity, ServerLevel world) {
        int attempts = 64;
        int radius = 5;
        for (int i = 0; i < attempts; ++i) {
            BlockPos.MutableBlockPos pos = blockPos.m_122032_().m_122184_(0, 0, 0);
            pos.m_142451_(pos.m_123341_() + world.f_46441_.m_188503_(radius) - world.f_46441_.m_188503_(radius));
            pos.m_142448_(blockPos.m_123342_());
            pos.m_142443_(pos.m_123343_() + world.f_46441_.m_188503_(radius) - world.f_46441_.m_188503_(radius));
            if (!world.m_45756_(entity, entity.m_20191_().m_82338_(pos))
                    || world.m_46855_(entity.m_20191_().m_82338_(pos))
                    || !(pos.m_203193_(blockPos.m_252807_()) <= (double) ((radius * 2) * (radius * 2)))) {
                continue;
            }
            blockPos = simulateOldSummonPositionPos(world, entity, pos);
            break;
        }
        return blockPos;
    }

    /** 旧版 SummonPosition(Level, Entity, BlockPos) → DDD 版本：AABB.move(BlockPos) 误用。 */
    private static BlockPos simulateOldSummonPositionPos(ServerLevel level, ServerPlayer entity, BlockPos pos) {
        if (!level.m_46749_(pos)) {
            return pos;
        }
        double groundY = BlockFinder.findGroundY(level, pos.m_123341_(), pos.m_123342_(), pos.m_123343_());
        BlockPos result = BlockPos.m_274561_(pos.m_123341_(), groundY, pos.m_123343_());
        AABB wrong = entity.m_20191_().m_82338_(result);
        if (level.m_45756_(entity, wrong) && !level.m_46855_(wrong)) {
            return result;
        }
        return pos;
    }

    /** 旧版 SummonPosition(Level, Entity, Vec3)：AABB.move(Vec3) 误用。 */
    private static Vec3 simulateOldSummonPositionVec(ServerLevel level, ServerPlayer entity, Vec3 vec3) {
        if (!level.m_46749_(BlockPos.m_274446_(vec3))) {
            return vec3;
        }
        double groundY = BlockFinder.findGroundY(level, vec3.f_82479_, vec3.f_82480_, vec3.f_82481_);
        Vec3 result = new Vec3(vec3.f_82479_, groundY, vec3.f_82481_);
        AABB wrong = entity.m_20191_().m_82383_(result);
        if (level.m_45756_(entity, wrong) && !level.m_46855_(wrong)) {
            return result;
        }
        return vec3;
    }

    private static boolean hasNoFocus(Inventory inventory) {
        boolean hasFocus = false;
        boolean hasWand = false;
        for (int i = 0; i < inventory.f_35974_.size(); i++) {
            ItemStack stack = inventory.m_8020_(i);
            if (stack.m_41720_() instanceof IFocus) {
                hasFocus = true;
            }
            if (stack.m_41720_() instanceof IWand) {
                hasWand = true;
            }
        }
        return hasWand && !hasFocus;
    }

    private static int indexOfFocus(Inventory inventory) {
        for (int i = 0; i < inventory.f_35974_.size(); i++) {
            ItemStack stack = inventory.m_8020_(i);
            if (!stack.m_41619_() && stack.m_41720_() instanceof IFocus) {
                return i;
            }
        }
        return -1;
    }

    private static void grant(ServerPlayer player, String id) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        int rc = server.m_129892_().m_230957_(player.m_20203_(),
                "give " + player.m_7755_().getString() + " " + id + " 1");
        LOG.info("[selftest] give {} -> rc={}", id, rc);
    }
}
