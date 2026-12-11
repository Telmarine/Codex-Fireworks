package com.tac5studios.codexfireworks.compat;

import com.mojang.serialization.Codec;
import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Where a block entity writes its saved data. This copy is for 1.21.6 and up, where block entities save through
 * ValueOutput. The data on disk is the same as before.
 */
public final class Out {

    private final ValueOutput out;

    public Out(ValueOutput out) {
        this.out = out;
    }

    public void putInt(String key, int value) {
        out.putInt(key, value);
    }

    public void putBoolean(String key, boolean value) {
        out.putBoolean(key, value);
    }

    public void putIntArray(String key, int[] value) {
        out.putIntArray(key, value);
    }

    /** The block's inventory, in the vanilla "Items" list. */
    public void items(NonNullList<ItemStack> items) {
        ContainerHelper.saveAllItems(out, items);
    }

    /** One item under key (nothing when empty). */
    public void item(String key, ItemStack stack) {
        if (!stack.isEmpty()) out.store(key, ItemStack.CODEC, stack);
    }

    /** A list of items with their slot numbers (empty slots skipped). */
    public void slotItems(String key, ItemStack[] stacks) {
        ValueOutput.TypedOutputList<ItemStackWithSlot> list = out.list(key, ItemStackWithSlot.CODEC);
        for (int i = 0; i < stacks.length; i++) {
            if (!stacks[i].isEmpty()) list.add(new ItemStackWithSlot(i, stacks[i]));
        }
    }

    public <T> void store(String key, Codec<T> codec, T value) {
        out.store(key, codec, value);
    }
}
