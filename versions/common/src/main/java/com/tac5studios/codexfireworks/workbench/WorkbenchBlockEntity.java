package com.tac5studios.codexfireworks.workbench;

import com.tac5studios.codexfireworks.compat.In;
import com.tac5studios.codexfireworks.compat.Out;
import com.tac5studios.codexfireworks.compat.PipeRules;
import com.tac5studios.codexfireworks.compat.Pipes;
import com.tac5studios.codexfireworks.config.Feature;
import com.tac5studios.codexfireworks.config.Features;
import com.tac5studios.codexfireworks.config.Limits;
import com.tac5studios.codexfireworks.copy.RocketCopy;
import com.tac5studios.codexfireworks.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Firework Workbench copying: a template rocket (set by sneak-right-clicking with it) and a small stock of
 * paper, gunpowder and firework stars fed by hoppers or pipes. Every few ticks it makes one copy of the
 * template into the output slot, which hoppers and pipes empty. Rockets are never taken in by pipes, so a
 * pipe that fills launchers can't feed a workbench by mistake.
 * The designer screen doesn't use any of this; it still gives its items back when it closes.
 */
public class WorkbenchBlockEntity extends BlockEntity implements PipeRules {

    public static final int PAPER = 0, GUNPOWDER = 1, STARS = 2, OUTPUT = 3, SIZE = 4;

    private final SimpleContainer stock = new SimpleContainer(SIZE) {
        @Override
        public void setChanged() {
            super.setChanged();
            WorkbenchBlockEntity.this.setChanged();
        }
    };
    private final Pipes pipes = new Pipes(this);
    private ItemStack template = ItemStack.EMPTY;
    private int progress;
    @Nullable
    private UUID owner;

    public WorkbenchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WORKBENCH.get(), pos, state);
    }

    public ItemStack template() {
        return template;
    }

    public void setTemplate(ItemStack stack) {
        template = stack.copyWithCount(1);
        progress = 0;
        setChanged();
    }

    public SimpleContainer stock() {
        return stock;
    }

    @Nullable
    public UUID owner() {
        return owner;
    }

    public void setOwner(@Nullable UUID owner) {
        this.owner = owner;
        setChanged();
    }

    /** Takes out the template and everything in stock (for the player taking them back, or the block breaking). */
    public List<ItemStack> takeAll() {
        List<ItemStack> out = new ArrayList<>();
        if (!template.isEmpty()) out.add(template);
        template = ItemStack.EMPTY;
        progress = 0;
        for (int i = 0; i < SIZE; i++) {
            ItemStack s = stock.removeItemNoUpdate(i);
            if (!s.isEmpty()) out.add(s);
        }
        setChanged();
        return out;
    }

    /** True when the template can be copied and there are enough materials and room for one more copy. */
    public boolean canCopy() {
        if (template.isEmpty() || !RocketCopy.copyable(template)) return false;
        if (count(PAPER, Items.PAPER) < Limits.COPY_PAPER.get()) return false;
        if (count(GUNPOWDER, Items.GUNPOWDER) < Limits.COPY_GUNPOWDER.get()) return false;
        if (count(STARS, Items.FIREWORK_STAR) < Limits.COPY_STARS.get()) return false;
        ItemStack out = stock.getItem(OUTPUT);
        return out.isEmpty() || (ItemStack.isSameItemSameComponents(out, template) && out.getCount() < out.getMaxStackSize());
    }

    private int count(int slot, net.minecraft.world.item.Item item) {
        ItemStack s = stock.getItem(slot);
        return s.is(item) ? s.getCount() : 0;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WorkbenchBlockEntity be) {
        if (!Features.on(Feature.WORKBENCH_COPYING) || !be.canCopy()) {
            be.progress = 0;
            return;
        }
        if (++be.progress < Limits.COPY_TICKS.get()) return;
        be.progress = 0;
        be.stock.removeItem(PAPER, Limits.COPY_PAPER.get());
        be.stock.removeItem(GUNPOWDER, Limits.COPY_GUNPOWDER.get());
        be.stock.removeItem(STARS, Limits.COPY_STARS.get());
        ItemStack out = be.stock.getItem(OUTPUT);
        if (out.isEmpty()) be.stock.setItem(OUTPUT, be.template.copyWithCount(1));
        else {
            out.grow(1);
            be.stock.setChanged();
        }
    }

    /** Item handler for hoppers and pipes. */
    public Pipes pipes() {
        return pipes;
    }

    @Override
    public SimpleContainer container() {
        return stock;
    }

    /** Paper, gunpowder and firework stars go in their own slot. */
    @Override
    public boolean pipeInsert(int slot, ItemStack stack) {
        if (!Features.on(Feature.WORKBENCH_COPYING)) return false;
        return switch (slot) {
            case PAPER -> stack.is(Items.PAPER);
            case GUNPOWDER -> stack.is(Items.GUNPOWDER);
            case STARS -> stack.is(Items.FIREWORK_STAR);
            default -> false;
        };
    }

    /** Only finished copies come out. */
    @Override
    public boolean pipeExtract(int slot) {
        return slot == OUTPUT;
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        write(new Out(tag, registries));
    }

    private void write(Out out) {
        NonNullList<ItemStack> list = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        for (int i = 0; i < SIZE; i++) list.set(i, stock.getItem(i));
        out.items(list);
        out.item("Template", template);
        out.putInt("Progress", progress);
        if (owner != null) out.putIntArray("Owner", UUIDUtil.uuidToIntArray(owner));
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        read(new In(tag, registries));
    }

    private void read(In in) {
        NonNullList<ItemStack> list = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        in.items(list);
        for (int i = 0; i < SIZE; i++) stock.setItem(i, list.get(i));
        template = in.item("Template");
        progress = in.getInt("Progress", 0);
        int[] o = in.getIntArray("Owner");
        owner = o.length == 4 ? UUIDUtil.uuidFromIntArray(o) : null;
    }

    /** 1.21.5 and up: the game calls this when the block is removed (the block's onRemove is gone there). */
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null) for (ItemStack s : takeAll()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), s);
    }
}
