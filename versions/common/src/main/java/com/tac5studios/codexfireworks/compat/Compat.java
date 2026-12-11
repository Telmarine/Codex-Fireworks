package com.tac5studios.codexfireworks.compat;

import com.google.gson.JsonElement;
import com.tac5studios.codexfireworks.show.ShowNames;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.Map;
import java.util.function.Consumer;

/** The calls that differ between Minecraft versions. {@link V#C} is the one for the running version. */
public interface Compat {

    String str(CompoundTag t, String key);

    int integer(CompoundTag t, String key);

    byte bytes(CompoundTag t, String key);

    long lng(CompoundTag t, String key);

    boolean bool(CompoundTag t, String key);

    CompoundTag compound(CompoundTag t, String key);

    ListTag list(CompoundTag t, String key);

    CompoundTag compoundAt(ListTag list, int i);

    int[] ints(CompoundTag t, String key);

    /** Reads every JSON file in data/&lt;namespace&gt;/&lt;folder&gt; on each data reload and hands them to apply. */
    void jsonFolder(String id, String folder, Consumer<Map<ResourceLocation, JsonElement>> apply);

    /** Hides the vanilla extra tooltip lines (the firework star list). */
    void hideExtraTooltip(ItemStack s);

    /** Marks a Pattern Card as drawn, so the item model shows the drawn card. */
    void markDrawn(ItemStack card);

    /** Lets the block's own use run but not the held item's. */
    void useBlockNotItem(PlayerInteractEvent.RightClickBlock e);

    ShowNames showNames(MinecraftServer server);

    void sound(Level level, BlockPos pos, SoundEvent sound, SoundSource source, float volume, float pitch);
}
