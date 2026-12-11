package com.tac5studios.codexfireworks.registry;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Item handlers for hoppers and pipes (Launcher, Firework Workbench). */
public final class ModCapabilities {

    private ModCapabilities() {}

    public static void register(RegisterCapabilitiesEvent e) {
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.LAUNCHER.get(), (be, side) -> be.pipes());
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.WORKBENCH.get(), (be, side) -> be.pipes());
    }
}
