package com.beatcraft.vr;

import com.beatcraft.vr.visor.VisorProvider;
import com.beatcraft.vr.vivecraft.VivecraftProvider;

import java.util.function.Predicate;

public final class Vr {
    private static VrProvider provider;

    private Vr() {}

    public static void init(Predicate<String> isModLoaded) {
        if (isModLoaded.test("vivecraft")) {
            provider = new VivecraftProvider();
        } else if (isModLoaded.test("visor")) {
            provider = new VisorProvider();
        } else {
            throw new IllegalStateException("Beatcraft requires Vivecraft or Visor");
        }
    }

    public static VrProvider get() {
        return provider;
    }
}
