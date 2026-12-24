package com.tsuo1951.simpleplatformbuilder;

import com.tsuo1951.simpleplatformbuilder.registry.ModBlocks;
import com.tsuo1951.simpleplatformbuilder.registry.ModItems;
import com.tsuo1951.simpleplatformbuilder.registry.ModBlockEntities;
import com.tsuo1951.simpleplatformbuilder.registry.ModMenus;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(SimplePlatformBuilder.MOD_ID)
public class SimplePlatformBuilder {
    public static final String MOD_ID = "simpleplatformbuilder";

    public SimplePlatformBuilder() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.register(bus);
        ModItems.register(bus);
        ModBlockEntities.register(bus);
        ModMenus.register(bus);
        bus.addListener(this::addCreativeItems);
    }

    private void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
            event.accept(ModItems.PLATFORM_BUILDER.get());
        }
    }
}
