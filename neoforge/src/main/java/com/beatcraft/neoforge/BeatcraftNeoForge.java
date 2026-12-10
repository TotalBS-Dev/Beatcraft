package com.beatcraft.neoforge;

import net.neoforged.fml.common.Mod;

import com.beatcraft.Beatcraft;

@Mod(ExampleMod.MOD_ID)
public final class ExampleModNeoForge {
    public ExampleModNeoForge() {
        // Run our common setup.
        Beatcraft.init();
    }
}
