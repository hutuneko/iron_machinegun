package com.hutuneko.iron_machinegun;

import com.hutuneko.iron_machinegun.gui.ScrollstockMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, IronsMachinegun.MODID);

    public static final RegistryObject<MenuType<ScrollstockMenu>> SCROLLSTOCK_MENU =
            MENUS.register("backpack",
                    () -> IForgeMenuType.create((windowId, inv, buf) -> {
                        ItemStack stack = buf.readItem();
                        return new ScrollstockMenu(windowId, inv, stack);
                    })
            );

    public static void register(IEventBus bus) {
        MENUS.register(bus);
    }
}