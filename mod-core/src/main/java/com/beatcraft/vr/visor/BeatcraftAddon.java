package com.beatcraft.vr.visor;

import com.beatcraft.Beatcraft;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.common.addon.VisorAddon;

public final class BeatcraftAddon implements VisorAddon {
    @Override
    public void onAddonLoad() {}

    @Override
    public @Nullable String getAddonPackagePath() {
        return "com.beatcraft.vr.visor";
    }

    @Override
    public @NotNull String getAddonId() {
        return Beatcraft.MOD_ID;
    }

    @Override
    public @NotNull Component getAddonName() {
        return Component.literal(Beatcraft.MOD_NAME);
    }

    @Override
    public String getModId() {
        return Beatcraft.MOD_ID;
    }
}
