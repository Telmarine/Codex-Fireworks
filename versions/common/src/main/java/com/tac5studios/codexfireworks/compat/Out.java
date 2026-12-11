package com.tac5studios.codexfireworks.compat;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;

/**
 * Where a block entity writes its saved data. This copy is for 1.21.3 - 1.21.5 (a compound tag); the builds for
 * 1.21.6 and up swap in their own copy of this file. The data on disk is the same either way.
 */
public final class Out {

    private final CompoundTag tag;
    private final HolderLookup.Provider registries;

    public Out(CompoundTag tag, HolderLookup.Provider registries) {
        this.tag = tag;
        this.registries = registries;
    }

    public void putInt(String key, int value) {
        tag.putInt(key, value);
    }

    public void putBoolean(String key, boolean value) {
        tag.putBoolean(key, value);
    }

    public void putIntArray(String key, int[] value) {
        tag.putIntArray(key, value);
    }

    /** The block's inventory, in the vanilla "Items" list. */
    public void items(NonNullList<ItemStack> items) {
        ContainerHelper.saveAllItems(tag, items, registries);
    }

    /** One item under key (nothing when empty). */
    public void item(String key, ItemStack stack) {
        if (!stack.isEmpty()) tag.put(key, stack.save(registries));
    }

    /** A list of items with their slot numbers (empty slots skipped). */
    public void slotItems(String key, ItemStack[] stacks) {
        ListTag list = new ListTag();
        for (int i = 0; i < stacks.length; i++) {
            if (stacks[i].isEmpty()) continue;
            CompoundTag t = new CompoundTag();
            t.putByte("Slot", (byte) i);
            list.add(stacks[i].save(registries, t));
        }
        tag.put(key, list);
    }

    public <T> void store(String key, Codec<T> codec, T value) {
        codec.encodeStart(NbtOps.INSTANCE, value).result().ifPresent(t -> tag.put(key, t));
    }
}
