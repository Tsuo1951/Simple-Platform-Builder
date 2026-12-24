package com.tsuo1951.simpleplatformbuilder.registry;

import com.tsuo1951.simpleplatformbuilder.SimplePlatformBuilder;
import com.tsuo1951.simpleplatformbuilder.menu.PlatformBuilderMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, SimplePlatformBuilder.MOD_ID);

    public static final RegistryObject<MenuType<PlatformBuilderMenu>> PLATFORM_BUILDER =
            MENUS.register("platform_builder", () -> IForgeMenuType.create(
                    (id, inventory, buffer) -> new PlatformBuilderMenu(id, inventory)));

    private ModMenus() {}

    public static void register(IEventBus bus) {
        MENUS.register(bus);
    }
}
