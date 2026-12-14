package com.beatcraft.item;

import com.beatcraft.Beatcraft;
//? if >= 1.21.11 {
/*import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
*///?} elif >= 1.21.3 {
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.world.item.Item;

import java.util.function.BiConsumer;

public class BeatcraftItems {
    public static Item SABER_ITEM;

    public static void register(
        //? if >= 1.21.11 {
        /*BiConsumer<Identifier, Item> registrar
        *///?} else {
        BiConsumer<ResourceLocation, Item> registrar
        //?}
    ) {
        SABER_ITEM = new SaberItem(
            new Item.Properties()
                //? if >= 1.21.3 {
                .setId(ResourceKey.create(Registries.ITEM, Beatcraft.id("saber")))
                //?}
                .stacksTo(1)
        );
        registrar.accept(Beatcraft.id("saber"), SABER_ITEM);
    }
}
