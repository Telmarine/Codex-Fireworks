package com.tac5studios.codexfireworks.compat.v5;

import com.google.gson.JsonElement;
import com.tac5studios.codexfireworks.CodexFireworks;
import com.tac5studios.codexfireworks.compat.Compat;
import com.tac5studios.codexfireworks.show.ShowNames;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.TriState;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Minecraft 1.21.5 and up. */
@SuppressWarnings("unused") // loaded by name in V
public class Compat5 implements Compat {

    private static final SavedDataType<ShowNames> SHOW_NAMES = new SavedDataType<>(ShowNames.FILE, ShowNames::new,
            CompoundTag.CODEC.xmap(ShowNames::load, n -> n.write(new CompoundTag())));

    @Override
    public String str(CompoundTag t, String key) {
        return t.getStringOr(key, "");
    }

    @Override
    public int integer(CompoundTag t, String key) {
        return t.getIntOr(key, 0);
    }

    @Override
    public byte bytes(CompoundTag t, String key) {
        return t.getByteOr(key, (byte) 0);
    }

    @Override
    public long lng(CompoundTag t, String key) {
        return t.getLongOr(key, 0L);
    }

    @Override
    public boolean bool(CompoundTag t, String key) {
        return t.getBooleanOr(key, false);
    }

    @Override
    public CompoundTag compound(CompoundTag t, String key) {
        return t.getCompoundOrEmpty(key);
    }

    @Override
    public ListTag list(CompoundTag t, String key) {
        return t.getListOrEmpty(key);
    }

    @Override
    public CompoundTag compoundAt(ListTag list, int i) {
        return list.getCompoundOrEmpty(i);
    }

    @Override
    public int[] ints(CompoundTag t, String key) {
        return t.getIntArray(key).orElse(new int[0]);
    }

    @Override
    public void jsonFolder(String id, String folder, Consumer<Map<ResourceLocation, JsonElement>> apply) {
        NeoForge.EVENT_BUS.addListener(AddServerReloadListenersEvent.class, e -> e.addListener(CodexFireworks.id(id),
                new SimpleJsonResourceReloadListener<>(ExtraCodecs.JSON, FileToIdConverter.json(folder)) {
                    @Override
                    protected void apply(@NotNull Map<ResourceLocation, JsonElement> files, @NotNull ResourceManager manager, @NotNull ProfilerFiller profiler) {
                        apply.accept(files);
                    }
                }));
    }

    @Override
    public void hideExtraTooltip(ItemStack s) {
        TooltipDisplay d = s.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT)
                .withHidden(DataComponents.FIREWORKS, true).withHidden(DataComponents.FIREWORK_EXPLOSION, true);
        s.set(DataComponents.TOOLTIP_DISPLAY, d);
    }

    @Override
    public void markDrawn(ItemStack card) {
        card.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(1f), List.of(), List.of(), List.of()));
    }

    @Override
    public void useBlockNotItem(PlayerInteractEvent.RightClickBlock e) {
        e.setUseBlock(TriState.TRUE);
        e.setUseItem(TriState.FALSE);
    }

    @Override
    public ShowNames showNames(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(SHOW_NAMES);
    }

    @Override
    public void sound(Level level, BlockPos pos, SoundEvent sound, SoundSource source, float volume, float pitch) {
        level.playSound(null, pos, sound, source, volume, pitch);
    }
}
