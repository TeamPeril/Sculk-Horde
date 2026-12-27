package com.github.sculkhorde.core;

import com.github.sculkhorde.common.screen.PerimeterWardEmitterMenu;
import com.github.sculkhorde.common.screen.SoulHarvesterMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.IContainerFactory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, SculkHorde.MOD_ID);

    public static final RegistryObject<MenuType<SoulHarvesterMenu>> SOUL_HARVESTER_MENU =
            registerMenuType("soul_harvester_menu", SoulHarvesterMenu::new);

    public static final RegistryObject<MenuType<PerimeterWardEmitterMenu>> PERIMETER_WARD_EMITTER_MENU =
            registerMenuType("perimeter_ward_emitter_menu", PerimeterWardEmitterMenu::new);


    private static <T extends AbstractContainerMenu> RegistryObject<MenuType<T>> registerMenuType(String name, IContainerFactory<T> factory) {
        return MENUS.register(name, () -> IForgeMenuType.create(factory));
    }

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
