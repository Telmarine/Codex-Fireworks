package com.tac5studios.codexfireworks.compat;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

/** What hoppers and pipes may put into or take out of a block's container. */
public interface PipeRules {

    SimpleContainer container();

    boolean pipeInsert(int slot, ItemStack stack);

    boolean pipeExtract(int slot);
}
