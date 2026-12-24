package com.tsuo1951.simpleplatformbuilder.registry;

import com.tsuo1951.simpleplatformbuilder.SimplePlatformBuilder;
import com.tsuo1951.simpleplatformbuilder.block.PlatformBuilderBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, SimplePlatformBuilder.MOD_ID);

    public static final RegistryObject<PlatformBuilderBlock> PLATFORM_BUILDER =
            BLOCKS.register("platform_builder", PlatformBuilderBlock::new);

    private ModBlocks() {}

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
