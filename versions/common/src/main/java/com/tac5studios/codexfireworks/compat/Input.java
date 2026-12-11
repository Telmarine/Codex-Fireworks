package com.tac5studios.codexfireworks.compat;

import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;

/** The keyboard calls that changed shape between Minecraft versions. This copy is for 1.21.3 - 1.21.8. */
public final class Input {

    private Input() {}

    public static boolean shiftDown() {
        return Screen.hasShiftDown();
    }

    /** Passes a key press on to a widget. */
    public static boolean press(GuiEventListener widget, int key, int scan, int mods) {
        return widget.keyPressed(key, scan, mods);
    }
}
