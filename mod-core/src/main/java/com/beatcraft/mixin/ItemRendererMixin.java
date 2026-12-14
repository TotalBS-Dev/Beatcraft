package com.beatcraft.mixin;

//? if >=1.21.10 {
import net.minecraft.client.Minecraft;
//?} else {
/*import net.minecraft.client.renderer.entity.ItemRenderer;
*///?}
//? if <1.21.10 {
/*import com.beatcraft.item.SaberItem;
import com.beatcraft.render.item.SaberItemRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
*///?}
//? if >=1.21.5 && <1.21.10 {
/*import net.minecraft.world.level.Level;
*///?}
//? if <1.21.5 {
/*import net.minecraft.client.resources.model.BakedModel;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


//? if >=1.21.10 {
@Mixin(Minecraft.class)
//?} else {
/*@Mixin(ItemRenderer.class)
*///?}
public abstract class ItemRendererMixin {

    //? if >=1.21.10 {
    @Inject(
        method = "<init>",
        at = @At("HEAD")
    )
    private static void beatcraft$render(CallbackInfo ci) {}
    //?} elif >=1.21.5 {
    /*@Inject(
        method = "renderStatic(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;IILcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;I)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void beatcraft$render(
        ItemStack stack, ItemDisplayContext displayContext, int packedLight,
        int packedOverlay, PoseStack poseStack, MultiBufferSource bufferSource,
        Level level, int seed, CallbackInfo ci
    ) {
        if (
            stack.getItem() instanceof SaberItem
                && SaberItemRenderer.render(
                    stack, displayContext, displayContext.leftHand(), poseStack, bufferSource, packedLight, packedOverlay
            )
        ) {
            ci.cancel();
        }
    }
    *///?} else {
    /*@Inject(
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
    *///?}

}
