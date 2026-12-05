package com.example.mixin;

import com.example.StorageClusterMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity, S extends EntityRenderState> {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void im_stv0l$cullDistantClutterEntities(T entity, Frustum frustum, double camX, double camY, double camZ, CallbackInfoReturnable<Boolean> cir) {
        if (!StorageClusterMod.fpsStabilizerEnabled || entity == null) {
            return;
        }
        if (entity instanceof ItemEntity || entity instanceof ItemFrame || entity instanceof ExperienceOrb
                || entity instanceof ArmorStand || entity instanceof Display) {
            double maxDist = StorageClusterMod.entityCullDistance;
            double dx = entity.getX() - camX;
            double dy = entity.getY() - camY;
            double dz = entity.getZ() - camZ;
            if (dx * dx + dy * dy + dz * dz > maxDist * maxDist) {
                cir.setReturnValue(false);
            }
        }
    }

    @Inject(method = "extractShadow", at = @At("HEAD"), cancellable = true)
    private void im_stv0l$skipEntityShadow(EntityRenderState state, Minecraft mc, Level level, CallbackInfo ci) {
        if (StorageClusterMod.noEntityShadowsEnabled) {
            state.shadowRadius = 0.0f;
            ci.cancel();
        }
    }
}
