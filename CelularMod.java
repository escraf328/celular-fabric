package com.example.celular;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class CelularMod implements ModInitializer {
    public static final String MODID = "celular";

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    /** El celular. Se registra en cliente y servidor. */
    public static final Item PHONE = Registry.register(
            BuiltInRegistries.ITEM,
            id("phone"),
            new Item(new Item.Properties().stacksTo(1)));

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(entries -> entries.accept(PHONE));
    }
}
