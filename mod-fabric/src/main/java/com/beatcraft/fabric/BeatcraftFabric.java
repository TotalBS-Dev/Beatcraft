package com.beatcraft.fabric;

import com.beatcraft.Beatcraft;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class BeatcraftFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Beatcraft.init(FabricLoader.getInstance()::isModLoaded);
    }
}
