package com.tsuo1951.simpleplatformbuilder.registry;

import com.tsuo1951.simpleplatformbuilder.SimplePlatformBuilder;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SimplePlatformBuilder.MOD_ID);

    public static final RegistryObject<BlockItem> PLATFORM_BUILDER =
            ITEMS.register("platform_builder",
                    () -> new BlockItem(ModBlocks.PLATFORM_BUILDER.get(), new Item.Properties()));

    private ModItems() {}

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
