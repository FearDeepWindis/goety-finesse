package com.goetyfocusrevert.util;

import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.LichdomHelper;
import com.Polarice3.Goety.utils.SEHelper;
import com.goetyfocusrevert.config.GoetyFocusRevertConfig;
import com.goetyfocusrevert.mixin.ServerPlayerInvulnerabilityAccessor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 饥饿吊坠（Goety 2.5.62）的新机制：
 * <ul>
 *   <li>不再吞食腐肉；改为由吊坠内储存的灵魂能量自动恢复饱食度。</li>
 *   <li>玩家击杀获得灵魂能量时，总能量的一半流入吊坠。</li>
 *   <li>能量超过容量 80% 时，致命伤害会先于不死图腾/灵魂方舟触发吊坠的复活：
 *       恢复 30% 最大生命值、获得 5 秒原版登录保护式无敌、清空灵魂能量并进入 180 秒冷却（只回血，不给 buff）。</li>
 *   <li>冷却期间所有效果失效：既不喂食也不吸收灵魂能量，满饱食进食和巫妖额外回血也全部停用；
 *       冷却状态使用原版 ItemCooldowns，因此物品栏/Curios 槽位会自动显示原版冷却白条。</li>
 *   <li>佩戴吊坠且不在冷却时，满饱食度也可以继续吃食物。</li>
 *   <li>巫妖靠灵魂回血，不能靠饱食度：巫妖不触发喂食。巫妖每次按 Goety 逻辑完成一次基础回血后，
 *       再消耗吊坠里的 50 灵魂能量（可配置）追加一次同样的回血，相当于一次恢复两次血量。</li>
 * </ul>
 */
public final class PendantOfHungerHelper {

    public static final String SOUL_TAG = "SoulEnergy";
    private static final String LEGACY_COOLDOWN_TAG = "ReviveCooldownEnd";

    private PendantOfHungerHelper() {
    }

    public static boolean isEnabled() {
        return GoetyFocusRevertConfig.PENDANT_ENABLED.get();
    }

    public static int capacity() {
        return GoetyFocusRevertConfig.PENDANT_SOUL_CAPACITY.get();
    }

    public static int getSoul(ItemStack stack) {
        CompoundTag tag = stack.m_41783_();
        if (tag == null) {
            return 0;
        }
        return Mth.m_14045_(tag.m_128451_(SOUL_TAG), 0, capacity());
    }

    public static void setSoul(ItemStack stack, int soul) {
        tag(stack).m_128405_(SOUL_TAG, Mth.m_14045_(soul, 0, capacity()));
    }

    private static CompoundTag tag(ItemStack stack) {
        CompoundTag tag = stack.m_41783_();
        if (tag == null) {
            tag = new CompoundTag();
            stack.m_41751_(tag);
        }
        return tag;
    }

    /**
     * 使用原版物品冷却系统，物品栏/Curios 槽位会自动绘制原版冷却白条。
     */
    public static boolean isOnCooldown(Player player) {
        return player.m_36335_().m_41519_(ModItems.PENDANT_OF_HUNGER.get());
    }

    public static void clearCooldown(Player player) {
        player.m_36335_().m_41527_(ModItems.PENDANT_OF_HUNGER.get());
    }

    public static void startCooldown(Player player) {
        int cooldownTicks = GoetyFocusRevertConfig.PENDANT_REVIVE_COOLDOWN_TICKS.get();
        if (cooldownTicks > 0) {
            player.m_36335_().m_41524_(ModItems.PENDANT_OF_HUNGER.get(), cooldownTicks);
        }
    }

    public static ItemStack getEquipped(Player player) {
        return CuriosFinder.findCurio(player, ModItems.PENDANT_OF_HUNGER.get());
    }

    public static boolean isWearingPendant(Player player) {
        return !getEquipped(player).m_41619_();
    }

    /**
     * 服务端每 tick 调用一次（只有装备在 Curios 槽位里的那一件吊坠）。
     */
    public static void serverTick(Player player, ItemStack pendant, Level level) {
        if (!isEnabled()) {
            return;
        }
        if (level.f_46443_) {
            return;
        }
        CompoundTag tag = tag(pendant);
        if (tag.m_128441_(LEGACY_COOLDOWN_TAG)) {
            tag.m_128473_(LEGACY_COOLDOWN_TAG);
        }
        int soul = Mth.m_14045_(tag.m_128451_(SOUL_TAG), 0, capacity());
        if (tag.m_128451_(SOUL_TAG) != soul) {
            tag.m_128405_(SOUL_TAG, soul);
        }
        boolean cooling = isOnCooldown(player);

        int cost = GoetyFocusRevertConfig.PENDANT_FEED_SOUL_COST.get();
        // 巫妖的饱食度被 Goety 固定为 17 且饥饿条隐藏，喂食对巫妖没有意义，也不应白白消耗吊坠能量。
        if (!cooling && !LichdomHelper.isLich(player) && soul >= cost && player.m_36324_().m_38721_()) {
            feed(player, GoetyFocusRevertConfig.PENDANT_FEED_HUNGER.get(),
                    (float) GoetyFocusRevertConfig.PENDANT_FEED_SATURATION.get().doubleValue());
            soul -= cost;
            setSoul(pendant, soul);
        }

    }

    /**
     * 每次喂食：1 格饱食度 = 2 点饥饿值；3 格饱和度 = 3 点饱和度。
     * FoodData#eat(int hunger, float modifier) 增加的饱和度是 hunger * modifier * 2。
     */
    private static void feed(Player player, int hungerPoints, float saturationPoints) {
        if (hungerPoints <= 0 && saturationPoints <= 0.0F) {
            return;
        }
        FoodData data = player.m_36324_();
        if (hungerPoints > 0) {
            float modifier = (saturationPoints / (2.0F * (float) hungerPoints));
            data.m_38707_(hungerPoints, modifier);
        } else {
            data.m_38717_(Math.min(data.m_38722_() + saturationPoints, (float) data.m_38702_()));
        }
    }

    /**
     * 玩家击杀获得灵魂时：吊坠分走总能量的一半（向下取整），剩余仍由 Goety 正常发放。
     */
    public static void routeKillSouls(Player player, int soulGain) {
        if (!isEnabled() || soulGain <= 0 || !isWearingPendant(player)) {
            SEHelper.increaseSouls(player, soulGain);
            return;
        }
        ItemStack pendant = getEquipped(player);
        if (pendant.m_41619_()) {
            SEHelper.increaseSouls(player, soulGain);
            return;
        }
        if (isOnCooldown(player)) {
            SEHelper.increaseSouls(player, soulGain);
            return;
        }
        int toPendant = soulGain / 2;
        if (toPendant <= 0) {
            SEHelper.increaseSouls(player, soulGain);
            return;
        }
        int stored = getSoul(pendant);
        int room = Math.max(0, capacity() - stored);
        int accepted = Math.min(toPendant, room);
        if (accepted > 0) {
            setSoul(pendant, stored + accepted);
        }
        int toPlayer = soulGain - accepted;
        if (toPlayer > 0) {
            SEHelper.increaseSouls(player, toPlayer);
        }
    }

    /**
     * 致命伤害保护：仅在「能量 > 80% 容量」且不在冷却时触发。
     * 只恢复到 30% 最大生命值，不提供任何额外效果。
     */
    public static boolean tryRevive(Player player, ItemStack pendant, Level level) {
        if (!isEnabled() || !GoetyFocusRevertConfig.PENDANT_REVIVE_ENABLED.get() || isOnCooldown(player)) {
            return false;
        }
        int cap = capacity();
        if (cap <= 0) {
            return false;
        }
        int soul = getSoul(pendant);
        int threshold = GoetyFocusRevertConfig.PENDANT_REVIVE_THRESHOLD_PERCENT.get();
        if ((long) soul * 100L <= (long) cap * (long) threshold) {
            return false;
        }
        float maxHealth = player.m_21233_();
        float heal = maxHealth * GoetyFocusRevertConfig.PENDANT_REVIVE_HEAL_PERCENT.get() / 100.0F;
        if (heal <= 0.0F) {
            return false;
        }
        player.m_21153_(Math.max(1.0F, heal));
        int consumePercent = GoetyFocusRevertConfig.PENDANT_REVIVE_SOUL_CONSUME_PERCENT.get();
        int consumed = (int) Math.ceil((double) soul * (double) consumePercent / 100.0D);
        setSoul(pendant, Math.max(0, soul - consumed));
        startCooldown(player);
        if (player instanceof ServerPlayer serverPlayer) {
            int invulnerableTicks = GoetyFocusRevertConfig.PENDANT_REVIVE_INVULNERABILITY_TICKS.get();
            if (invulnerableTicks > 0) {
                ((ServerPlayerInvulnerabilityAccessor) serverPlayer).goetyfocusrevert$setSpawnInvulnerableTime(invulnerableTicks);
            }
        }
        return true;
    }

    /**
     * 巫妖每次按 Goety 逻辑完成一次基础回血后调用：若吊坠不在冷却、玩家仍未满血且吊坠灵魂足够，
     * 扣除配置的灵魂能量（默认 50），返回 true 表示应再追加一次相同回血。
     */
    public static boolean trySpendForLichExtraHeal(Player player) {
        if (!isEnabled() || !GoetyFocusRevertConfig.PENDANT_LICH_EXTRA_HEAL_ENABLED.get() || isOnCooldown(player)) {
            return false;
        }
        if (player.m_21223_() >= player.m_21233_()) {
            return false;
        }
        int cost = GoetyFocusRevertConfig.PENDANT_LICH_EXTRA_HEAL_SOUL_COST.get();
        if (cost <= 0) {
            return false;
        }
        ItemStack pendant = getEquipped(player);
        if (pendant.m_41619_()) {
            return false;
        }
        int soul = getSoul(pendant);
        if (soul < cost) {
            return false;
        }
        setSoul(pendant, soul - cost);
        return true;
    }

    public static void appendTooltip(ItemStack stack, Level level, List<Component> tooltip) {
        // 把 Goety 原版的「腐肉: x」提示行换成灵魂能量提示。
        tooltip.removeIf(line -> line.m_214077_() instanceof TranslatableContents contents
                && "info.goety.hunger_pendent.amount".equals(contents.m_237508_()));
        int soul = getSoul(stack);
        int cap = capacity();
        tooltip.add(Component.m_237110_("tooltip.goety_finesse.pendant_soul", soul, cap));
    }

    public static boolean isBarVisible(ItemStack stack) {
        return stack.m_41783_() != null;
    }

    public static int getBarWidth(ItemStack stack) {
        int cap = capacity();
        if (cap <= 0) {
            return 0;
        }
        return Mth.m_14045_(Math.round((float) getSoul(stack) * 13.0F / (float) cap), 0, 13);
    }

    public static int getBarColor(ItemStack stack) {
        int cap = capacity();
        float fraction = cap <= 0 ? 0.0F : (float) getSoul(stack) / (float) cap;
        fraction = Math.min(1.0F, Math.max(0.0F, fraction));
        float red = 0.35F + 0.45F * fraction;
        float green = 0.20F + 0.20F * fraction;
        return Mth.m_14169_(red, green, 1.0F);
    }
}
