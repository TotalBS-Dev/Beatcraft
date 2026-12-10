package com.beatcraft.forge;

import com.beatcraft.Beatcraft;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

@Mod(Beatcraft.MOD_ID)
public final class BeatcraftForge {
    public BeatcraftForge() {
        Beatcraft.init(id -> ModList.get().isLoaded(id));
    }
}
