package com.tac5studios.codexfireworks.compat;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

/** Item handler for hoppers and pipes, limited by the block's {@link PipeRules}. */
public final class Pipes implements IItemHandler {

    private final PipeRules rules;
    private final SimpleContainer items;

    public Pipes(PipeRules rules) {
        this.rules = rules;
        this.items = rules.container();
    }

    @Override
    public int getSlots() {
        return items.getContainerSize();
    }

    @Override
    public @NotNull ItemStack getStackInSlot(int slot) {
        return items.getItem(slot);
    }

    @Override
    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || !isItemValid(slot, stack)) return stack;
        ItemStack in = items.getItem(slot);
        if (!in.isEmpty() && !ItemStack.isSameItemSameComponents(in, stack)) return stack;
        int moved = Math.min(stack.getMaxStackSize() - in.getCount(), stack.getCount());
        if (moved <= 0) return stack;
        if (!simulate) {
            if (in.isEmpty()) items.setItem(slot, stack.copyWithCount(moved));
            else {
                in.grow(moved);
                items.setChanged();
            }
        }
        return stack.copyWithCount(stack.getCount() - moved);
    }

    @Override
    public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount <= 0 || !rules.pipeExtract(slot)) return ItemStack.EMPTY;
        ItemStack in = items.getItem(slot);
        if (in.isEmpty()) return ItemStack.EMPTY;
        int n = Math.min(amount, in.getCount());
        return simulate ? in.copyWithCount(n) : items.removeItem(slot, n);
    }

    @Override
    public int getSlotLimit(int slot) {
        return 64;
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return rules.pipeInsert(slot, stack);
    }
}
