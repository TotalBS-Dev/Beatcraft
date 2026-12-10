package com.beatcraft.neoforge;

import com.beatcraft.Beatcraft;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;

@Mod(Beatcraft.MOD_ID)
public final class BeatcraftNeoForge {
    public BeatcraftNeoForge() {
        Beatcraft.init(id -> ModList.get().isLoaded(id));
    }
}
