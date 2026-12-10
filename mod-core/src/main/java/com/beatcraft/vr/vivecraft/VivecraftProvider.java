package com.beatcraft.vr.vivecraft;

import com.beatcraft.vr.VrProvider;
import net.minecraft.world.entity.player.Player;
import org.vivecraft.api.VRAPI;

public final class VivecraftProvider implements VrProvider {
    @Override
    public boolean isInVr(Player player) {
        return VRAPI.instance().isVRPlayer(player);
    }
}
