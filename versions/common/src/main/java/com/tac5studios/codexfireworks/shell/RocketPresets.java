package com.tac5studios.codexfireworks.shell;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import com.tac5studios.codexfireworks.CodexFireworks;
import com.tac5studios.codexfireworks.compat.V;
import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/**
 * Loads the rocket presets from data/<namespace>/rocket_presets/*.json (server side).
 * Built-in presets ship in the mod's own data; a datapack file with the same path replaces one,
 * and "enabled": false hides it. Reloaded with vanilla /reload.
 */
public final class RocketPresets {

    private static volatile Map<String, RocketPreset> presets = Collections.emptyMap();

    private RocketPresets() {}

    /** Loads the presets from datapacks on every data reload. */
    public static void register() {
        V.C.jsonFolder("rocket_presets", "rocket_presets", RocketPresets::apply);
    }

    private static void apply(Map<ResourceLocation, JsonElement> files) {
        Map<String, RocketPreset> out = new TreeMap<>();
        files.forEach((id, json) -> RocketPreset.CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(err -> CodexFireworks.LOGGER.error("[Fireworks] Rocket preset {} is broken: {}", id, err))
                .filter(RocketPreset::enabled)
                .ifPresent(p -> out.put(key(id), p)));
        presets = Collections.unmodifiableMap(out);
        CodexFireworks.LOGGER.info("[Fireworks] {} rocket preset(s) loaded.", out.size());
    }

    /** Presets of this mod are called by their plain name ("golden_willow"); others keep the namespace. */
    private static String key(ResourceLocation id) {
        return id.getNamespace().equals(CodexFireworks.MOD_ID) ? id.getPath() : id.toString();
    }

    public static Map<String, RocketPreset> all() {
        return presets;
    }

    public static RocketPreset get(String id) {
        return presets.get(id);
    }
}
