package com.beatcraft.mixin;

import com.beatcraft.item.SaberItem;
import com.beatcraft.render.item.SaberItemRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {

    @Inject(
        method = "render",
        at = @At("HEAD"),
        cancellable = true
    )
    private void beatcraft$render(
        ItemStack itemStack, ItemDisplayContext displayContext, boolean leftHand,
        PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight,
        int combinedOverlay, BakedModel model, CallbackInfo ci
    ) {
        if (
            itemStack.getItem() instanceof SaberItem
                && SaberItemRenderer.render(
                    itemStack, displayContext, leftHand, poseStack, bufferSource, combinedLight, combinedOverlay
            )
        ) {
            ci.cancel();
        }
    }

}
