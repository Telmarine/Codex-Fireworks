package com.tac5studios.codexfireworks.compat;

/** Picks the {@link Compat} for the Minecraft version the game runs. */
public final class V {

    public static final Compat C = load();

    private V() {}

    private static boolean has(String cls) {
        try {
            Class.forName(cls, false, V.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    private static String pick() {
        if (has("net.minecraft.world.entity.EntityReference")) return "v5.Compat5";                     // 1.21.5 and up
        if (has("net.neoforged.neoforge.event.AddServerReloadListenersEvent")) return "v4.Compat4";    // 1.21.4
        return "v3.Compat3";                                                                           // 1.21.3
    }

    private static Compat load() {
        String impl = pick();
        try {
            return (Compat) Class.forName("com.tac5studios.codexfireworks.compat." + impl, true, V.class.getClassLoader())
                    .getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("[Fireworks] No support for this Minecraft version (" + impl + ")", e);
        }
    }
}
