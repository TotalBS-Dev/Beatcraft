package com.beatcraft.item;

import com.beatcraft.Beatcraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.function.BiConsumer;

public class BeatcraftItems {
    public static Item SABER_ITEM;

    public static void register(BiConsumer<ResourceLocation, Item> registrar) {
        SABER_ITEM = new SaberItem(new Item.Properties().stacksTo(1));
        registrar.accept(Beatcraft.id("saber"), SABER_ITEM);
    }
}
