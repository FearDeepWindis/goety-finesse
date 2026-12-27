package com.goetyfocusrevert.capability;

import com.Polarice3.Goety.api.items.magic.ITotem;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.blocks.entities.ArcaBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.CursedCageBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.CursedInfuserBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.GrimInfuserBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.SoulAbsorberBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.SoulMenderBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.TrainingBlockEntity;
import com.Polarice3.Goety.common.crafting.CursedInfuserRecipes;
import com.Polarice3.Goety.common.crafting.SoulAbsorberRecipes;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.extensions.IForgeItemStack;
import net.minecraftforge.items.IItemHandler;

/**
 * Safe Forge item handler for Goety workstations whose Container insertion
 * methods have side effects (placeItem splits an item out of the supplied
 * stack). SidedInvWrapper calls those methods during simulation and can both
 * consume and duplicate items, so this handler implements simulate/execute
 * semantics itself and only calls placeItem when actually inserting.
 */
public final class GoetyContainerHandler implements IItemHandler {

    private final WorldlyContainer container;

    public GoetyContainerHandler(WorldlyContainer container) {
        this.container = container;
    }

    public static boolean supports(WorldlyContainer container) {
        return container instanceof CursedInfuserBlockEntity
                || container instanceof GrimInfuserBlockEntity
                || container instanceof SoulAbsorberBlockEntity
                || container instanceof SoulMenderBlockEntity
                || container instanceof TrainingBlockEntity;
    }

    @Override
    public int getSlots() {
        if (this.container instanceof GrimInfuserBlockEntity) {
            return 64;
        }
        return 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        if (slot < 0 || slot >= this.getSlots()) {
            return ItemStack.f_41583_;
        }
        if (this.container instanceof TrainingBlockEntity) {
            return ItemStack.f_41583_;
        }
        return this.container.m_8020_(slot);
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        if (slot < 0 || slot >= this.getSlots() || stack.m_41619_()) {
            return false;
        }
        if (!(this.container instanceof BlockEntity blockEntity)) {
            return false;
        }
        Level level = blockEntity.m_58904_();
        if (level == null || level.f_46443_) {
            return false;
        }
        BlockPos pos = blockEntity.m_58899_();

        if (this.container instanceof CursedInfuserBlockEntity cursed) {
            Optional<CursedInfuserRecipes> recipe = cursed.getRecipes(stack);
            return recipe.isPresent() && !recipe.get().isGrim() && hasSpawner(level, pos);
        }
        if (this.container instanceof GrimInfuserBlockEntity grim) {
            return grim.getRecipes(stack).isPresent() && hasSpawner(level, pos);
        }
        if (this.container instanceof SoulAbsorberBlockEntity absorber) {
            return absorber.getRecipes(stack).isPresent() && hasArca(level, pos);
        }
        if (this.container instanceof SoulMenderBlockEntity) {
            boolean repairable = ((IForgeItemStack) (Object) stack).isRepairable();
            boolean validItem = (stack.m_41768_() && repairable)
                    || stack.m_41720_() instanceof ITotem;
            return validItem && hasCursedCage(level, pos);
        }
        if (this.container instanceof TrainingBlockEntity training) {
            return training.isFuel(stack)
                    && training.amountTrainLeft() < training.maxTrainAmount();
        }
        return false;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.m_41619_() || slot < 0 || slot >= this.getSlots()) {
            return stack;
        }
        if (!this.isItemValid(slot, stack)) {
            return stack;
        }

        if (this.container instanceof TrainingBlockEntity training) {
            if (slot != 0) {
                return stack;
            }
            if (simulate) {
                return remainingAfterOne(stack);
            }
            ItemStack one = stack.m_41777_();
            one.m_41764_(1);
            return training.placeItem(one) ? remainingAfterOne(stack) : stack;
        }

        int firstEmpty = this.firstEmptySlot();
        if (firstEmpty < 0) {
            return stack;
        }
        if (this.container instanceof GrimInfuserBlockEntity && simulate) {
            // InventoryHelper simulates a whole-handler insertion by walking slots
            // sequentially without mutating state. Goety's infuser fills its first
            // empty slot, so predict one item per empty slot along that walk.
            if (!this.container.m_8020_(slot).m_41619_()) {
                return stack;
            }
            return remainingAfterOne(stack);
        }
        if (slot != firstEmpty) {
            return stack;
        }
        if (simulate) {
            return remainingAfterOne(stack);
        }
        return this.placeOne(stack) ? remainingAfterOne(stack) : stack;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return ItemStack.f_41583_;
    }

    private int firstEmptySlot() {
        if (this.container instanceof CursedInfuserBlockEntity
                || this.container instanceof GrimInfuserBlockEntity) {
            for (int i = 0; i < this.getSlots(); ++i) {
                if (this.container.m_8020_(i).m_41619_()) {
                    return i;
                }
            }
            return -1;
        }
        return this.container.m_8020_(0).m_41619_() ? 0 : -1;
    }

    private boolean placeOne(ItemStack stack) {
        ItemStack one = stack.m_41777_();
        one.m_41764_(1);
        if (this.container instanceof CursedInfuserBlockEntity cursed) {
            Optional<CursedInfuserRecipes> recipe = cursed.getRecipes(stack);
            return recipe.isPresent() && cursed.placeItem(one, recipe.get().getCookingTime());
        }
        if (this.container instanceof GrimInfuserBlockEntity grim) {
            Optional<CursedInfuserRecipes> recipe = grim.getRecipes(stack);
            return recipe.isPresent() && grim.placeItem(one, recipe.get().getCookingTime());
        }
        if (this.container instanceof SoulAbsorberBlockEntity absorber) {
            Optional<SoulAbsorberRecipes> recipe = absorber.getRecipes(stack);
            return recipe.isPresent() && absorber.placeItem(one, recipe.get().getCookingTime());
        }
        if (this.container instanceof SoulMenderBlockEntity mender) {
            return mender.placeItem(one);
        }
        return false;
    }

    private static ItemStack remainingAfterOne(ItemStack stack) {
        int count = stack.m_41613_() - 1;
        if (count <= 0) {
            return ItemStack.f_41583_;
        }
        ItemStack remainder = stack.m_41777_();
        remainder.m_41764_(count);
        return remainder;
    }

    private static boolean hasSpawner(Level level, BlockPos pos) {
        return level.m_8055_(pos.m_7495_()).m_60713_(Blocks.f_50085_);
    }

    private static boolean hasArca(Level level, BlockPos pos) {
        BlockPos below = pos.m_7495_();
        if (!level.m_8055_(below).m_60713_(ModBlocks.ARCA_BLOCK.get())) {
            return false;
        }
        return level.m_7702_(below) instanceof ArcaBlockEntity arca && arca.getPlayer() != null;
    }

    private static boolean hasCursedCage(Level level, BlockPos pos) {
        BlockPos below = pos.m_7495_();
        if (!level.m_8055_(below).m_60713_(ModBlocks.CURSED_CAGE_BLOCK.get())) {
            return false;
        }
        return level.m_7702_(below) instanceof CursedCageBlockEntity cage
                && !cage.getItem().m_41619_();
    }
}
