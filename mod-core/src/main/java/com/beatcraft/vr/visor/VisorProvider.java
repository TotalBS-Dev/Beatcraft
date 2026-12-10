package com.beatcraft.vr.visor;

import com.beatcraft.vr.VrProvider;
import net.minecraft.world.entity.player.Player;
import org.vmstudio.visor.api.VisorAPI;

public final class VisorProvider implements VrProvider {
    public VisorProvider() {
        VisorAPI.registerAddon(new BeatcraftAddon());
    }

    @Override
    public boolean isInVr(Player player) {
        return VisorAPI.getVRPlayer(player) != null;
    }
}
