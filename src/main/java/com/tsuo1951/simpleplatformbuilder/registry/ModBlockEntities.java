package com.tsuo1951.simpleplatformbuilder.registry;

import com.tsuo1951.simpleplatformbuilder.SimplePlatformBuilder;
import com.tsuo1951.simpleplatformbuilder.blockentity.PlatformBuilderBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> TYPES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, SimplePlatformBuilder.MOD_ID);

    public static final RegistryObject<BlockEntityType<PlatformBuilderBlockEntity>> PLATFORM_BUILDER =
            TYPES.register("platform_builder", () -> BlockEntityType.Builder.of(
                    PlatformBuilderBlockEntity::new, ModBlocks.PLATFORM_BUILDER.get()).build(null));

    private ModBlockEntities() {}

    public static void register(IEventBus bus) {
        TYPES.register(bus);
    }
}
