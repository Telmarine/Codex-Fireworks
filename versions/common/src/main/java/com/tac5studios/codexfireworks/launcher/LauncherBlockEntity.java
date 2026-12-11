package com.tac5studios.codexfireworks.launcher;

import com.tac5studios.codexfireworks.compat.In;
import com.tac5studios.codexfireworks.compat.Out;
import com.tac5studios.codexfireworks.compat.PipeRules;
import com.tac5studios.codexfireworks.compat.Pipes;
import com.tac5studios.codexfireworks.compat.V;
import com.tac5studios.codexfireworks.config.Feature;
import com.tac5studios.codexfireworks.config.Features;
import com.tac5studios.codexfireworks.config.Limits;
import com.tac5studios.codexfireworks.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.UUID;

/**
 * Launcher: holds up to 9 stacks of firework rockets and fires them on a redstone pulse
 * (a volley of "count" rockets, "interval" ticks apart) or when a Show Controller cue says so.
 * Settings: direction (yaw), tilt (angle from straight up), random spread, count and interval.
 *
 * <p>Slot memory: every slot remembers the last rocket put in it. Hoppers and pipes put a rocket back into
 * a slot that remembers the same rocket, and only use an empty slot that remembers nothing, so shows that
 * fire from fixed slots keep working while the launcher is refilled. The Clear button forgets the empty slots.
 */
public class LauncherBlockEntity extends BlockEntity implements MenuProvider, PipeRules {

    public static final int SLOTS = 9;
    /** Index of each setting in the menu data. */
    public static final int YAW = 0, ANGLE = 1, SPREAD = 2, COUNT = 3, INTERVAL = 4, DATA_COUNT = 5;

    private final SimpleContainer items = new SimpleContainer(SLOTS) {
        @Override
        public void setChanged() {
            super.setChanged();
            remember();
            LauncherBlockEntity.this.setChanged();
        }

        @Override
        public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
            return stack.is(Items.FIREWORK_ROCKET);
        }
    };

    /** The rocket each slot last held (count 1), or empty. */
    private final ItemStack[] memory = new ItemStack[SLOTS];
    private final Pipes pipes = new Pipes(this);

    private int yaw = 0, angle = 0, spread = 0, count = 1, interval = 10;
    private int nextSlot = 0;
    private boolean powered;
    @Nullable
    private UUID owner;

    /** Shots waiting to go: each is {slot (-1 = next rocket), ticks to wait after the previous shot}. */
    private final Deque<int[]> queue = new ArrayDeque<>();
    private long lastShot = -1000;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int i) {
            return switch (i) {
                case YAW -> yaw;
                case ANGLE -> angle;
                case SPREAD -> spread;
                case COUNT -> count;
                case INTERVAL -> interval;
                default -> 0;
            };
        }

        @Override
        public void set(int i, int v) {
            switch (i) {
                case YAW -> yaw = v;
                case ANGLE -> angle = v;
                case SPREAD -> spread = v;
                case COUNT -> count = v;
                case INTERVAL -> interval = v;
                default -> { }
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public LauncherBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LAUNCHER.get(), pos, state);
        Arrays.fill(memory, ItemStack.EMPTY);
    }

    public SimpleContainer items() {
        return items;
    }

    @Nullable
    public UUID owner() {
        return owner;
    }

    public void setOwner(@Nullable UUID owner) {
        this.owner = owner;
        setChanged();
    }

    // ---- settings (changed by the menu buttons) ----

    /** Button ids: 0/1 direction -/+, 2/3 tilt, 4/5 spread, 6/7 count, 8/9 interval, 10 test shot, 11 clear slot memory. */
    public void button(int id, boolean big) {
        int minInterval = Limits.MIN_INTERVAL.get();
        switch (id) {
            case 0 -> yaw = Math.floorMod(yaw - 15, 360);
            case 1 -> yaw = Math.floorMod(yaw + 15, 360);
            case 2 -> angle = Math.max(0, angle - 5);
            case 3 -> angle = Math.min(60, angle + 5);
            case 4 -> spread = Math.max(0, spread - 2);
            case 5 -> spread = Math.min(30, spread + 2);
            case 6 -> count = Math.max(1, count - 1);
            case 7 -> count = Math.min(9, count + 1);
            case 8 -> interval = Math.max(minInterval, interval - (big ? 10 : 1));
            case 9 -> interval = Math.min(100, interval + (big ? 10 : 1));
            case 10 -> fire(-1, 0);
            case 11 -> clearSlotMemory();
            default -> { }
        }
        interval = Math.max(minInterval, interval);
        setChanged();
    }

    /** One setting (YAW, ANGLE, SPREAD, COUNT, INTERVAL). */
    public int setting(int i) {
        return data.get(i);
    }

    /** Set one setting, kept inside the same ranges as the buttons. */
    public void setSetting(int i, int v) {
        switch (i) {
            case YAW -> yaw = Math.floorMod(v, 360);
            case ANGLE -> angle = Mth.clamp(v, 0, 60);
            case SPREAD -> spread = Mth.clamp(v, 0, 30);
            case COUNT -> count = Mth.clamp(v, 1, 9);
            case INTERVAL -> interval = Mth.clamp(v, Limits.MIN_INTERVAL.get(), 100);
            default -> { }
        }
        setChanged();
    }

    // ---- slot memory ----

    /** Every filled slot remembers its rocket. */
    private void remember() {
        for (int i = 0; i < SLOTS; i++) {
            ItemStack s = items.getItem(i);
            if (!s.isEmpty() && !ItemStack.isSameItemSameComponents(s, memory[i])) memory[i] = s.copyWithCount(1);
        }
    }

    /** Forget what the empty slots held. Filled slots keep remembering their rocket. */
    public void clearSlotMemory() {
        Arrays.fill(memory, ItemStack.EMPTY);
        remember();
        setChanged();
    }

    /** The rocket this slot remembers (empty when none). */
    public ItemStack remembered(int slot) {
        return memory[slot];
    }

    /**
     * Where a piped rocket goes: the first slot that remembers the same rocket and has room,
     * else the first empty slot that remembers nothing. -1 when there's no place for it.
     */
    public int slotFor(ItemStack stack) {
        if (!stack.is(Items.FIREWORK_ROCKET)) return -1;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack in = items.getItem(i);
            if (ItemStack.isSameItemSameComponents(memory[i], stack)
                    && (in.isEmpty() || (ItemStack.isSameItemSameComponents(in, stack) && in.getCount() < in.getMaxStackSize()))) return i;
        }
        for (int i = 0; i < SLOTS; i++) {
            if (items.getItem(i).isEmpty() && memory[i].isEmpty()) return i;
        }
        return -1;
    }

    /** Item handler for hoppers and pipes: rockets in by slot memory, nothing out. */
    public Pipes pipes() {
        return pipes;
    }

    @Override
    public SimpleContainer container() {
        return items;
    }

    /** Only the slot that slot memory picks takes the rocket. */
    @Override
    public boolean pipeInsert(int slot, ItemStack stack) {
        return Features.on(Feature.LAUNCHERS) && Features.on(Feature.LAUNCHER_PIPES) && slotFor(stack) == slot;
    }

    @Override
    public boolean pipeExtract(int slot) {
        return false;
    }

    // ---- firing ----

    /** Redstone changed. A rising edge fires a volley. */
    public void redstone(boolean now) {
        if (now && !powered) volley();
        powered = now;
        setChanged();
    }

    /** "count" rockets, "interval" ticks apart. */
    public void volley() {
        for (int i = 0; i < count; i++) fire(-1, i == 0 ? 0 : interval);
    }

    /**
     * Queue one shot. The server limit min_interval_ticks is always kept between two shots.
     *
     * @param slot 0-8, or -1 for the next rocket in turn
     * @param wait ticks to wait after the previous shot
     */
    public void fire(int slot, int wait) {
        if (queue.size() < 64) queue.add(new int[]{slot, wait});
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LauncherBlockEntity be) {
        int[] next = be.queue.peek();
        if (next == null) return;
        if (!Features.on(Feature.LAUNCHERS)) {
            be.queue.clear();
            return;
        }
        long now = level.getGameTime();
        if (now - be.lastShot < Math.max(next[1], Limits.MIN_INTERVAL.get())) return;
        be.queue.poll();
        be.lastShot = now;
        be.launch(level, pos, next[0]);
    }

    private void launch(Level level, BlockPos pos, int slot) {
        ItemStack stack = take(slot);
        if (stack.isEmpty()) {
            V.C.sound(level, pos, SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 1f, 1.2f);
            return;
        }
        RandomSource r = level.getRandom();
        double x = pos.getX() + 0.5, y = pos.getY() + 1.05, z = pos.getZ() + 0.5;
        FireworkRocketEntity rocket;
        if (angle == 0 && spread == 0) {
            rocket = new FireworkRocketEntity(level, x, y, z, stack);
        } else {
            double tilt = Math.toRadians(angle + (r.nextDouble() * 2 - 1) * spread);
            double turn = Math.toRadians(yaw + (r.nextDouble() * 2 - 1) * spread * 3);
            Vec3 dir = new Vec3(-Math.sin(turn) * Math.sin(tilt), Math.cos(tilt), Math.cos(turn) * Math.sin(tilt));
            rocket = new FireworkRocketEntity(level, stack, x, y, z, true);
            rocket.shoot(dir.x, dir.y, dir.z, 1.1f, 0f);
        }
        level.addFreshEntity(rocket);
        V.C.sound(level, pos, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 3f, 1f);
    }

    /** Take one rocket from this slot, or from the next filled slot in turn when slot is -1 or empty. */
    private ItemStack take(int slot) {
        if (slot >= 0 && slot < SLOTS && !items.getItem(slot).isEmpty()) {
            return items.removeItem(slot, 1);
        }
        for (int k = 0; k < SLOTS; k++) {
            int i = Mth.positiveModulo(nextSlot + k, SLOTS);
            if (!items.getItem(i).isEmpty()) {
                nextSlot = (i + 1) % SLOTS;
                return items.removeItem(i, 1);
            }
        }
        return ItemStack.EMPTY;
    }

    public int rocketCount() {
        int n = 0;
        for (int i = 0; i < SLOTS; i++) n += items.getItem(i).getCount();
        return n;
    }

    // ---- saving ----

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        write(new Out(tag, registries));
    }

    private void write(Out out) {
        NonNullList<ItemStack> list = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        for (int i = 0; i < SLOTS; i++) list.set(i, items.getItem(i));
        out.items(list);
        out.putInt("Yaw", yaw);
        out.putInt("Angle", angle);
        out.putInt("Spread", spread);
        out.putInt("Count", count);
        out.putInt("Interval", interval);
        out.putInt("NextSlot", nextSlot);
        out.putBoolean("Powered", powered);
        if (owner != null) out.putIntArray("Owner", UUIDUtil.uuidToIntArray(owner));
        out.slotItems("SlotMemory", memory);
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        read(new In(tag, registries));
    }

    private void read(In in) {
        NonNullList<ItemStack> list = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        in.items(list);
        for (int i = 0; i < SLOTS; i++) items.setItem(i, list.get(i));
        yaw = in.getInt("Yaw", 0);
        angle = in.getInt("Angle", 0);
        spread = in.getInt("Spread", 0);
        count = in.getInt("Count", 1);
        interval = in.getInt("Interval", 10);
        nextSlot = in.getInt("NextSlot", 0);
        powered = in.getBoolean("Powered");
        int[] o = in.getIntArray("Owner");
        owner = o.length == 4 ? UUIDUtil.uuidFromIntArray(o) : null;
        ItemStack[] mem = in.slotItems("SlotMemory", SLOTS);
        System.arraycopy(mem, 0, memory, 0, SLOTS);
        remember(); // launchers from before slot memory remember what they hold
    }

    // ---- menu ----

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("container.codex_fireworks.launcher");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, @NotNull Inventory inv, @NotNull Player player) {
        return new LauncherMenu(id, inv, this, data);
    }

    /** 1.21.5 and up: the game calls this when the block is removed (the block's onRemove is gone there). */
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null) Containers.dropContents(level, pos, items());
    }
}
