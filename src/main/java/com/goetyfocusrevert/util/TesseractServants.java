package com.goetyfocusrevert.util;

import com.Polarice3.Goety.common.items.magic.EsotericTesseract;
import com.goetyfocusrevert.enchant.ModEnchantments;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;

/**
 * 方匣里那些「已经收进去的仆从」（它们在 NBT 里只是一份快照）的逐秒维护：
 * 回生附魔回血、净化附魔清负面状态。
 */
public final class TesseractServants {

    private static final String HEALTH = "Health";
    private static final String ATTRIBUTES = "Attributes";
    private static final String MAX_HEALTH = "minecraft:generic.max_health";
    private static final String[] EFFECT_KEYS = {"active_effects", "ActiveEffects"};

    private TesseractServants() {
    }

    /** 每 20 tick 调用一次；只有带对应附魔时才动 NBT。 */
    public static void tick(ItemStack stack) {
        if (!(stack.m_41720_() instanceof EsotericTesseract)) {
            return;
        }
        boolean heal = TesseractCosts.level(stack, ModEnchantments.TESSERACT_RESTORATION) > 0;
        boolean purge = TesseractCosts.level(stack, ModEnchantments.TESSERACT_PURGE) > 0;
        if (!heal && !purge) {
            return;
        }
        CompoundTag root = stack.m_41783_();
        if (root == null) {
            return;
        }
        for (String key : new ArrayList<>(root.m_128431_())) {
            if (!key.contains("Servant")) {
                continue;
            }
            CompoundTag servant = root.m_128469_(key);
            if (servant == null) {
                continue;
            }
            if (heal) {
                healOne(servant);
            }
            if (purge) {
                purgeOne(servant);
            }
        }
    }

    /** 每秒回最大生命的 1%，不超过上限。 */
    private static void healOne(CompoundTag servant) {
        float max = maxHealth(servant);
        float health = servant.m_128457_(HEALTH);
        if (max <= 0.0f || health <= 0.0f || health >= max) {
            return;
        }
        float amount = Math.max(0.1f, max * 0.01f);
        servant.m_128350_(HEALTH, Math.min(max, health + amount));
    }

    /** 从存档里的 Attributes 读最大生命（只认基础值，够用）。 */
    private static float maxHealth(CompoundTag servant) {
        ListTag attributes = servant.m_128437_(ATTRIBUTES, 10);
        if (attributes == null) {
            return 0.0f;
        }
        for (int i = 0; i < attributes.size(); ++i) {
            CompoundTag attribute = attributes.m_128728_(i);
            if (attribute == null || !MAX_HEALTH.equals(attribute.m_128461_("Name"))) {
                continue;
            }
            return (float) attribute.m_128459_("Base");
        }
        return 0.0f;
    }

    /** 把所有负面状态从快照里删掉，正面状态原样保留。 */
    private static void purgeOne(CompoundTag servant) {
        for (String key : EFFECT_KEYS) {
            if (!servant.m_128441_(key)) {
                continue;
            }
            ListTag effects = servant.m_128437_(key, 10);
            if (effects == null || effects.size() == 0) {
                continue;
            }
            ListTag kept = new ListTag();
            for (int i = 0; i < effects.size(); ++i) {
                CompoundTag effect = effects.m_128728_(i);
                if (effect == null) {
                    continue;
                }
                boolean negative = false;
                try {
                    MobEffectInstance instance = MobEffectInstance.m_19560_(effect);
                    negative = instance != null && !instance.m_19544_().m_8093_();
                } catch (RuntimeException ignored) {
                    // 存档里的效果 id 不认识（比如移除了某个模组）就当它无害，原样保留
                }
                if (negative) {
                    continue;
                }
                kept.add(effect);
            }
            if (kept.size() != effects.size()) {
                servant.m_128365_(key, kept);
            }
        }
    }
}
