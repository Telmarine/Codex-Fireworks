package com.tac5studios.codexfireworks.compat;

import com.mojang.serialization.Codec;
import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Where a block entity reads its saved data. This copy is for 1.21.6 and up, where block entities load through
 * ValueInput. The data on disk is the same as before.
 */
public final class In {

    private final ValueInput in;

    public In(ValueInput in) {
        this.in = in;
    }

    public int getInt(String key, int fallback) {
        return in.getIntOr(key, fallback);
    }

    public boolean getBoolean(String key) {
        return in.getBooleanOr(key, false);
    }

    public int[] getIntArray(String key) {
        return in.getIntArray(key).orElse(new int[0]);
    }

    public void items(NonNullList<ItemStack> items) {
        ContainerHelper.loadAllItems(in, items);
    }

    public ItemStack item(String key) {
        return in.read(key, ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }

    public ItemStack[] slotItems(String key, int size) {
        ItemStack[] out = new ItemStack[size];
        Arrays.fill(out, ItemStack.EMPTY);
        for (ItemStackWithSlot s : in.listOrEmpty(key, ItemStackWithSlot.CODEC)) {
            if (s.isValidInContainer(size)) out[s.slot()] = s.stack();
        }
        return out;
    }

    /** Reads key with codec; broken data is reported by the game itself on these versions. */
    public <T> Optional<T> read(String key, Codec<T> codec, Consumer<String> onError) {
        return in.read(key, codec);
    }
}
