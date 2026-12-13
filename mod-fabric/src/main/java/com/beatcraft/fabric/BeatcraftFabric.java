package com.beatcraft.fabric;

import com.beatcraft.Beatcraft;
import com.beatcraft.fabric.commands.FabricCommands;
import com.beatcraft.item.BeatcraftItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public final class BeatcraftFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Beatcraft.init(FabricLoader.getInstance()::isModLoaded);
        BeatcraftItems.register(
            (id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item)
        );
        FabricCommands.init();
    }
}
