package com.hutuneko.iron_machinegun;

import com.hutuneko.iron_machinegun.item.ItemScrollstock;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, IronsMachinegun.MODID);

    public static final RegistryObject<Item> SCROLL_STOCK =
            ITEMS.register("scroll_stock", () ->
                    new ItemScrollstock(new Item.Properties()
                            .stacksTo(1)
                    )
            );
    public static final RegistryObject<Item> SCROLLS =
            ITEMS.register("scrolls", () ->
                    new Item(new Item.Properties()));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}