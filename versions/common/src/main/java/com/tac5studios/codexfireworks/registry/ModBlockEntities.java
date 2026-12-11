package com.tac5studios.codexfireworks.registry;

import com.tac5studios.codexfireworks.CodexFireworks;
import com.tac5studios.codexfireworks.launcher.LauncherBlockEntity;
import com.tac5studios.codexfireworks.show.ShowControllerBlockEntity;
import com.tac5studios.codexfireworks.workbench.WorkbenchBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Block entities: Launcher (rockets + settings), Show Controller (show + linked launchers) and Firework Workbench (copying). */
public final class ModBlockEntities {

    static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CodexFireworks.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LauncherBlockEntity>> LAUNCHER =
            TYPES.register("launcher", () -> new BlockEntityType<>(LauncherBlockEntity::new, ModBlocks.LAUNCHER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShowControllerBlockEntity>> SHOW_CONTROLLER =
            TYPES.register("show_controller", () -> new BlockEntityType<>(ShowControllerBlockEntity::new, ModBlocks.SHOW_CONTROLLER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WorkbenchBlockEntity>> WORKBENCH =
            TYPES.register("firework_workbench", () -> new BlockEntityType<>(WorkbenchBlockEntity::new, ModBlocks.WORKBENCH.get()));

    private ModBlockEntities() {}

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
    }
}
