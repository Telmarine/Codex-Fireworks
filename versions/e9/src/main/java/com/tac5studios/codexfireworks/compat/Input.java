package com.tac5studios.codexfireworks.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.input.KeyEvent;

/** The keyboard calls that changed shape between Minecraft versions. This copy is for 1.21.9 and up. */
public final class Input {

    private Input() {}

    public static boolean shiftDown() {
        return Minecraft.getInstance().hasShiftDown();
    }

    /** Passes a key press on to a widget. */
    public static boolean press(GuiEventListener widget, int key, int scan, int mods) {
        return widget.keyPressed(new KeyEvent(key, scan, mods));
    }
}
