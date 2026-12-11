package com.tac5studios.codexfireworks.client;

import com.tac5studios.codexfireworks.CodexFireworks;
import com.tac5studios.codexfireworks.pattern.PatternCardItem;
import com.tac5studios.codexfireworks.registry.ModItems;
import com.tac5studios.codexfireworks.show.ShowCardItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.List;

/** Puts the Pattern Card and Show Card details right under the item name. */
@EventBusSubscriber(modid = CodexFireworks.MOD_ID, value = Dist.CLIENT)
public final class Tooltips {

    private Tooltips() {}

    @SubscribeEvent
    @SuppressWarnings("unused") // called by the event bus
    public static void onTooltip(ItemTooltipEvent e) {
        ItemStack stack = e.getItemStack();
        List<Component> lines = new ArrayList<>();
        if (stack.is(ModItems.PATTERN_CARD.get())) PatternCardItem.describe(stack, lines);
        else if (stack.is(ModItems.SHOW_CARD.get())) ShowCardItem.describe(stack, lines);
        else return;
        List<Component> tip = e.getToolTip();
        tip.addAll(Math.min(1, tip.size()), lines);
    }
}
