package com.goetyfocusrevert.util;

import com.Polarice3.Goety.api.entities.IMobCrafter;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Reflection-only bridge that lets Goety's crafting/furnace goals treat
 * Sophisticated Storage / Sophisticated Backpacks containers and placed
 * Traveler's Backpack blocks with workstation upgrades (smelting/furnace,
 * smoking/smoker, blasting/blast furnace, crafting, anvil, stonecutter) as
 * the matching workstation.
 *
 * <p>No optional-mod classes are referenced at compile time. Sophisticated
 * Storage/Backpacks upgrade slots are found through
 * {@code getStorageWrapper().getUpgradeHandler()}; placed Traveler's Backpack
 * blocks expose them through
 * {@code getWrapper().getUpgradeManager().getUpgradesHandler()}. When the
 * optional mod is absent the reflection calls simply fail and the original
 * Goety logic keeps working.</p>
 */
public final class WorkstationCompat {

    private static final String AUTO_PREFIX = "auto_";
    // Sophisticated Storage/Backpacks use smelting/smoking/blasting_upgrade;
    // Traveler's Backpack uses furnace/smoker/blast_furnace_upgrade.
    private static final String[] FURNACE_UPGRADES = {"smelting_upgrade", "furnace_upgrade"};
    private static final String[] SMOKER_UPGRADES = {"smoking_upgrade", "smoker_upgrade"};
    private static final String[] BLAST_FURNACE_UPGRADES = {"blasting_upgrade", "blast_furnace_upgrade"};
    private static final String CRAFTING = "crafting_upgrade";
    private static final String ANVIL = "anvil_upgrade";
    private static final String STONECUTTER = "stonecutter_upgrade";

    private WorkstationCompat() {
    }

    /**
     * True when the block state itself already is a furnace for the crafter, or
     * when it is a modded container whose upgrades turn it into a furnace-type
     * workstation accepted by that crafter.
     */
    public static boolean isFurnace(Level level, BlockPos pos, BlockState state, IMobCrafter crafter) {
        if (state == null || crafter == null) {
            return false;
        }
        try {
            if (crafter.isFurnace(state)) {
                return true;
            }
        } catch (Throwable ignored) {
            // fall through to compatibility handling
        }
        if (level == null || pos == null) {
            return false;
        }
        List<String> upgrades = upgradePaths(level.m_7702_(pos));
        if (upgrades.isEmpty()) {
            return false;
        }
        if (hasUpgrade(upgrades, FURNACE_UPGRADES) && acceptsFurnace(crafter, vanillaBlock("furnace"))) {
            return true;
        }
        if (hasUpgrade(upgrades, SMOKER_UPGRADES) && acceptsFurnace(crafter, vanillaBlock("smoker"))) {
            return true;
        }
        return hasUpgrade(upgrades, BLAST_FURNACE_UPGRADES)
                && acceptsFurnace(crafter, vanillaBlock("blast_furnace"));
    }

    /**
     * True when the block state itself already is a crafting station for the
     * crafter, or when it is a modded container with a crafting/anvil/
     * stonecutter upgrade that the crafter accepts.
     */
    public static boolean isCraftTable(Level level, BlockPos pos, BlockState state, IMobCrafter crafter) {
        if (state == null || crafter == null) {
            return false;
        }
        try {
            if (crafter.isCraftTable(state)) {
                return true;
            }
        } catch (Throwable ignored) {
            // fall through to compatibility handling
        }
        if (level == null || pos == null) {
            return false;
        }
        List<String> upgrades = upgradePaths(level.m_7702_(pos));
        if (upgrades.isEmpty()) {
            return false;
        }
        if (hasUpgrade(upgrades, CRAFTING) && acceptsCraftTable(crafter, vanillaBlock("crafting_table"))) {
            return true;
        }
        if (hasUpgrade(upgrades, ANVIL) && acceptsCraftTable(crafter, vanillaBlock("anvil"))) {
            return true;
        }
        return hasUpgrade(upgrades, STONECUTTER) && acceptsCraftTable(crafter, vanillaBlock("stonecutter"));
    }

    private static boolean acceptsFurnace(IMobCrafter crafter, BlockState state) {
        if (state == null) {
            return false;
        }
        try {
            return crafter.isFurnace(state);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean acceptsCraftTable(IMobCrafter crafter, BlockState state) {
        if (state == null) {
            return false;
        }
        try {
            return crafter.isCraftTable(state);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean hasUpgrade(List<String> upgrades, String... names) {
        for (String name : names) {
            String auto = AUTO_PREFIX + name;
            for (String id : upgrades) {
                if (id.equals(name) || id.endsWith(":" + name)
                        || id.equals(auto) || id.endsWith(":" + auto)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static List<String> upgradePaths(BlockEntity blockEntity) {
        if (blockEntity == null) {
            return List.of();
        }
        try {
            IItemHandler itemHandler = findUpgradeHandler(blockEntity);
            if (itemHandler == null) {
                return List.of();
            }
            List<String> ids = new ArrayList<>();
            for (int i = 0; i < itemHandler.getSlots(); ++i) {
                try {
                    ItemStack stack = itemHandler.getStackInSlot(i);
                    if (stack == null || stack.m_41619_()) {
                        continue;
                    }
                    ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.m_41720_());
                    if (key != null) {
                        ids.add(key.m_135815_());
                    }
                } catch (Throwable ignored) {
                    // ignore a single unreadable upgrade slot
                }
            }
            return ids;
        } catch (Throwable ignored) {
            return List.of();
        }
    }

    private static IItemHandler findUpgradeHandler(BlockEntity blockEntity) {
        // Sophisticated Storage / Sophisticated Backpacks
        try {
            Object wrapper = invokeNoArg(blockEntity, "getStorageWrapper");
            if (wrapper != null) {
                Object handler = invokeNoArg(wrapper, "getUpgradeHandler");
                if (handler instanceof IItemHandler itemHandler) {
                    return itemHandler;
                }
            }
        } catch (Throwable ignored) {
            // not a Sophisticated container
        }
        // Traveler's Backpack placed block entity
        try {
            Object wrapper = invokeNoArg(blockEntity, "getWrapper");
            if (wrapper != null) {
                Object manager = invokeNoArg(wrapper, "getUpgradeManager");
                if (manager != null) {
                    Object handler = invokeNoArg(manager, "getUpgradesHandler");
                    if (handler instanceof IItemHandler itemHandler) {
                        return itemHandler;
                    }
                }
            }
        } catch (Throwable ignored) {
            // not a Traveler's Backpack block entity
        }
        return null;
    }

    private static Object invokeNoArg(Object target, String methodName) throws Exception {
        Method method = target.getClass().getMethod(methodName);
        try {
            method.setAccessible(true);
        } catch (Throwable ignored) {
            // public methods may still be invokable without setAccessible
        }
        return method.invoke(target);
    }

    private static BlockState vanillaBlock(String path) {
        try {
            Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("minecraft", path));
            return block == null ? null : block.m_49966_();
        } catch (Throwable ignored) {
            return null;
        }
    }
}
