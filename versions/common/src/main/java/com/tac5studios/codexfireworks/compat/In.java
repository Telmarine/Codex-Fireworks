package com.tac5studios.codexfireworks.compat;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Where a block entity reads its saved data. This copy is for 1.21.3 - 1.21.5 (a compound tag); the builds for
 * 1.21.6 and up swap in their own copy of this file. The data on disk is the same either way.
 */
public final class In {

    private final CompoundTag tag;
    private final HolderLookup.Provider registries;

    public In(CompoundTag tag, HolderLookup.Provider registries) {
        this.tag = tag;
        this.registries = registries;
    }

    public int getInt(String key, int fallback) {
        return tag.contains(key) ? V.C.integer(tag, key) : fallback;
    }

    public boolean getBoolean(String key) {
        return V.C.bool(tag, key);
    }

    public int[] getIntArray(String key) {
        return V.C.ints(tag, key);
    }

    public void items(NonNullList<ItemStack> items) {
        ContainerHelper.loadAllItems(tag, items, registries);
    }

    public ItemStack item(String key) {
        return tag.contains(key) ? ItemStack.parse(registries, V.C.compound(tag, key)).orElse(ItemStack.EMPTY) : ItemStack.EMPTY;
    }

    public ItemStack[] slotItems(String key, int size) {
        ItemStack[] out = new ItemStack[size];
        Arrays.fill(out, ItemStack.EMPTY);
        for (Tag t : V.C.list(tag, key)) {
            CompoundTag c = (CompoundTag) t;
            int i = V.C.bytes(c, "Slot");
            if (i >= 0 && i < size) out[i] = ItemStack.parse(registries, c).orElse(ItemStack.EMPTY);
        }
        return out;
    }

    /** Reads key with codec; onError gets the reason when the data is broken. */
    public <T> Optional<T> read(String key, Codec<T> codec, Consumer<String> onError) {
        Tag t = tag.get(key);
        return t == null ? Optional.empty() : codec.parse(NbtOps.INSTANCE, t).resultOrPartial(onError);
    }
}
