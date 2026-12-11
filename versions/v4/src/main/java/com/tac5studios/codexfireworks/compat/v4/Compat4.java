package com.tac5studios.codexfireworks.compat.v4;

import com.google.gson.JsonElement;
import com.tac5studios.codexfireworks.CodexFireworks;
import com.tac5studios.codexfireworks.compat.v3.Compat3;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Minecraft 1.21.4. */
@SuppressWarnings("unused") // loaded by name in V
public class Compat4 extends Compat3 {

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
    public void markDrawn(ItemStack card) {
        card.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(1f), List.of(), List.of(), List.of()));
    }
}
