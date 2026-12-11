package com.tac5studios.codexfireworks.compat.v3;

import com.google.gson.JsonElement;
import com.tac5studios.codexfireworks.compat.Compat;
import com.tac5studios.codexfireworks.show.ShowNames;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Unit;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.function.Consumer;

/** Minecraft 1.21.3. */
@SuppressWarnings("unused") // loaded by name in V
public class Compat3 implements Compat {

    @Override
    public String str(CompoundTag t, String key) {
        return t.getString(key);
    }

    @Override
    public int integer(CompoundTag t, String key) {
        return t.getInt(key);
    }

    @Override
    public byte bytes(CompoundTag t, String key) {
        return t.getByte(key);
    }

    @Override
    public long lng(CompoundTag t, String key) {
        return t.getLong(key);
    }

    @Override
    public boolean bool(CompoundTag t, String key) {
        return t.getBoolean(key);
    }

    @Override
    public CompoundTag compound(CompoundTag t, String key) {
        return t.getCompound(key);
    }

    @Override
    public ListTag list(CompoundTag t, String key) {
        return t.getList(key, Tag.TAG_COMPOUND);
    }

    @Override
    public CompoundTag compoundAt(ListTag list, int i) {
        return list.getCompound(i);
    }

    @Override
    public int[] ints(CompoundTag t, String key) {
        return t.getIntArray(key);
    }

    @Override
    public void jsonFolder(String id, String folder, Consumer<Map<ResourceLocation, JsonElement>> apply) {
        NeoForge.EVENT_BUS.addListener(AddReloadListenerEvent.class, e -> e.addListener(new SimpleJsonResourceReloadListener<>(ExtraCodecs.JSON, folder) {
            @Override
            protected void apply(@NotNull Map<ResourceLocation, JsonElement> files, @NotNull ResourceManager manager, @NotNull ProfilerFiller profiler) {
                apply.accept(files);
            }
        }));
    }

    @Override
    public void hideExtraTooltip(ItemStack s) {
        s.set(DataComponents.HIDE_ADDITIONAL_TOOLTIP, Unit.INSTANCE);
    }

    @Override
    public void markDrawn(ItemStack card) {
        card.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(1));
    }

    @Override
    public void useBlockNotItem(PlayerInteractEvent.RightClickBlock e) {
        e.setUseBlock(TriState.TRUE);
        e.setUseItem(TriState.FALSE);
    }

    @Override
    public ShowNames showNames(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(ShowNames::new, (tag, reg) -> ShowNames.load(tag)), ShowNames.FILE);
    }

    @Override
    public void sound(Level level, BlockPos pos, SoundEvent sound, SoundSource source, float volume, float pitch) {
        level.playSound(null, pos, sound, source, volume, pitch);
    }
}
