package com.beatcraft.item;

import com.beatcraft.interop.mesh.MeshData;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector4fc;

public interface VrBeatcraftItem {
    MeshData mesh();
    Vector4fc color(ItemStack stack);
}
