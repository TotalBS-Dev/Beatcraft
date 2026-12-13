package com.beatcraft.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class SaberItemRenderer {

    public static boolean render(
        ItemStack stack,
        ItemDisplayContext context,
        boolean leftHand,
        PoseStack pose,
        MultiBufferSource buffers,
        int light,
        int overlay
    ) {
        return false;
    }

}
