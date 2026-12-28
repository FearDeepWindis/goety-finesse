package com.goetyfocusrevert.util;

import com.Polarice3.Goety.common.ritual.RitualRequirements;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.BlockFinder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Ritual site rules:
 * - End and Adept Nether rituals can be held directly in their native dimension/biome.
 *   In any other place their original block structure is required instead.
 * - Expert Nether requires the Adept Nether requirement first, then its own structure,
 *   except inside a Nether Fortress (an Adept-compatible place) where its own blocks
 *   are not needed.
 */
public final class RitualCompat {

    private RitualCompat() {
    }

    public static boolean endRequirement(Player player, BlockPos pos, Level level) {
        if (isEndRegion(level, pos)) {
            return true;
        }
        return RitualRequirements.getStructures("end", player, pos, level);
    }

    public static boolean adeptNetherRequirement(Player player, BlockPos pos, Level level) {
        if (isNetherRegion(level, pos)) {
            return true;
        }
        return RitualRequirements.getStructures("adept_nether", player, pos, level);
    }

    public static boolean expertNetherRequirement(Player player, BlockPos pos, Level level) {
        if (!adeptNetherRequirement(player, pos, level)) {
            return false;
        }
        if (inNetherFortress(level, pos)) {
            return true;
        }
        return RitualRequirements.getStructures("expert_nether", player, pos, level);
    }

    public static boolean isEndRegion(Level level, BlockPos pos) {
        return level.m_46472_() == Level.f_46430_
                || level.m_204166_(pos).m_203656_(BiomeTags.f_215818_);
    }

    public static boolean isNetherRegion(Level level, BlockPos pos) {
        return level.m_6042_().f_63857_()
                || level.m_204166_(pos).m_203656_(BiomeTags.f_207612_);
    }

    public static boolean inNetherFortress(Level level, BlockPos pos) {
        if (level instanceof ServerLevel serverLevel) {
            return BlockFinder.findStructure(serverLevel, pos, ModTags.Structures.CAN_SUMMON_WITHER_SKELETONS);
        }
        return false;
    }
}
