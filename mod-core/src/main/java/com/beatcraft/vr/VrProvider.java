package com.beatcraft.vr;

import net.minecraft.world.entity.player.Player;

/** Everything Beatcraft needs from a VR mod. Use only Minecraft and Beatcraft types here. */
public interface VrProvider {
    boolean isInVr(Player player);
}
