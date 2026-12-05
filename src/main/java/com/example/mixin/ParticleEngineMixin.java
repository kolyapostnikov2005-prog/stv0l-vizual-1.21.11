package com.example.mixin;

import com.example.FeatureControlClient;
import com.example.StorageClusterMod;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Unique
    private static final Set<ParticleType<?>> im_stv0l$HEAVY_AMBIENT_PARTICLES = Set.of(
            ParticleTypes.SMOKE, ParticleTypes.LARGE_SMOKE, ParticleTypes.WHITE_SMOKE,
            ParticleTypes.CAMPFIRE_COSY_SMOKE, ParticleTypes.CAMPFIRE_SIGNAL_SMOKE,
            ParticleTypes.CLOUD, ParticleTypes.MYCELIUM, ParticleTypes.PORTAL,
            ParticleTypes.REVERSE_PORTAL, ParticleTypes.FALLING_DUST, ParticleTypes.ASH,
            ParticleTypes.WHITE_ASH, ParticleTypes.DRIPPING_WATER, ParticleTypes.DRIPPING_LAVA,
            ParticleTypes.DRIPPING_HONEY, ParticleTypes.DRIPPING_OBSIDIAN_TEAR,
            ParticleTypes.DRIPPING_DRIPSTONE_LAVA, ParticleTypes.DRIPPING_DRIPSTONE_WATER,
            ParticleTypes.RAIN, ParticleTypes.BUBBLE, ParticleTypes.BUBBLE_POP,
            ParticleTypes.SPORE_BLOSSOM_AIR, ParticleTypes.CRIMSON_SPORE, ParticleTypes.WARPED_SPORE);
    @Unique
    private static final Set<ParticleType<?>> im_stv0l$BLOCK_BREAK_PARTICLES = Set.of(
            ParticleTypes.BLOCK, ParticleTypes.BLOCK_CRUMBLE, ParticleTypes.DUST_PILLAR);
    @Unique
    private static final Set<ParticleType<?>> im_stv0l$EXPLOSION_PARTICLES = Set.of(
            ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, ParticleTypes.FLASH, ParticleTypes.FIREWORK);

    @Unique
    private long im_stv0l$windowStartMs = 0L;
    @Unique
    private int im_stv0l$spawnedInWindow = 0;

    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void im_stv0l$filterParticles(ParticleOptions options, double x, double y, double z, double xd, double yd, double zd, CallbackInfoReturnable<Particle> cir) {
        ParticleType<?> type = options.getType();
        if (FeatureControlClient.isActive("hidepotionparticles", StorageClusterMod.hideFirstPersonPotionParticles) && type == ParticleTypes.ENTITY_EFFECT) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.player != null && mc.options != null && mc.options.getCameraType().isFirstPerson()) {
                double dx = x - mc.player.getX();
                double dy = y - (mc.player.getY() + 1.0);
                double dz = z - mc.player.getZ();
                if (dx * dx + dy * dy + dz * dz < 2.25) {
                    cir.setReturnValue(null);
                    return;
                }
            }
        }
        if (StorageClusterMod.optimizeParticlesEnabled && im_stv0l$HEAVY_AMBIENT_PARTICLES.contains(type)) {
            cir.setReturnValue(null);
            return;
        }
        if (StorageClusterMod.noBlockBreakParticlesEnabled && im_stv0l$BLOCK_BREAK_PARTICLES.contains(type)) {
            cir.setReturnValue(null);
            return;
        }
        if (StorageClusterMod.noExplosionParticlesEnabled && im_stv0l$EXPLOSION_PARTICLES.contains(type)) {
            cir.setReturnValue(null);
            return;
        }
        if (StorageClusterMod.fpsStabilizerEnabled) {
            long now = System.currentTimeMillis();
            if (now - this.im_stv0l$windowStartMs >= 1000L) {
                this.im_stv0l$windowStartMs = now;
                this.im_stv0l$spawnedInWindow = 0;
            }
            if (++this.im_stv0l$spawnedInWindow > StorageClusterMod.maxParticlesPerSec) {
                cir.setReturnValue(null);
            }
        }
    }
}
