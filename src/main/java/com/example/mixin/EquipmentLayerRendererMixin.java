package com.example.mixin;

import com.example.ArmorVisualsHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EquipmentLayerRenderer.class)
public abstract class EquipmentLayerRendererMixin {
    @Unique
    private static final ThreadLocal<EquipmentClientInfo.LayerType> im_stv0l$layerType = new ThreadLocal<>();
    @Unique
    private static final ThreadLocal<ItemStack> im_stv0l$stack = new ThreadLocal<>();

    @Inject(
            method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
            at = @At("HEAD")
    )
    private <S> void im_stv0l$captureArmorContext(
            EquipmentClientInfo.LayerType layerType,
            ResourceKey<EquipmentAsset> asset,
            Model<? super S> model,
            S state,
            ItemStack stack,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int light,
            Identifier playerTexture,
            int outlineColor,
            int order,
            CallbackInfo ci) {
        im_stv0l$layerType.set(layerType);
        im_stv0l$stack.set(stack);
    }

    @ModifyVariable(
            method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
            at = @At("HEAD"),
            ordinal = 0,
            argsOnly = true
    )
    private SubmitNodeCollector im_stv0l$wrapArmorCollector(SubmitNodeCollector collector) {
        return ArmorVisualsHandler.wrapCollector(collector, im_stv0l$layerType.get(), im_stv0l$stack.get());
    }

    @Inject(
            method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
            at = @At("RETURN")
    )
    private <S> void im_stv0l$clearArmorContext(
            EquipmentClientInfo.LayerType layerType,
            ResourceKey<EquipmentAsset> asset,
            Model<? super S> model,
            S state,
            ItemStack stack,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int light,
            Identifier playerTexture,
            int outlineColor,
            int order,
            CallbackInfo ci) {
        im_stv0l$layerType.remove();
        im_stv0l$stack.remove();
    }
}
