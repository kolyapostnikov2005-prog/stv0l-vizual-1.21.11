package com.example.mixin;

import com.example.FeatureControlClient;
import com.example.StorageClusterMod;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.FireworkParticles;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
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
    private static final ThreadLocal<Deque<Boolean>> im_stv0l$pendingDrops = ThreadLocal.withInitial(ArrayDeque::new);

    @Unique
    private long im_stv0l$windowStartMs = 0L;
    @Unique
    private int im_stv0l$spawnedInWindow = 0;

    @Inject(method = "createParticle", at = @At("HEAD"))
    private void im_stv0l$markFilteredCreate(ParticleOptions options, double x, double y, double z, double xd, double yd, double zd, CallbackInfoReturnable<Particle> cir) {
        boolean drop = false;
        ParticleType<?> type = options != null ? options.getType() : null;
        if (type != null) {
            if (FeatureControlClient.isActive("hidepotionparticles", StorageClusterMod.hideFirstPersonPotionParticles) && type == ParticleTypes.ENTITY_EFFECT) {
                Minecraft mc = Minecraft.getInstance();
                if (mc != null && mc.player != null && mc.options != null && mc.options.getCameraType().isFirstPerson()) {
                    double dx = x - mc.player.getX();
                    double dy = y - (mc.player.getY() + 1.0);
                    double dz = z - mc.player.getZ();
                    if (dx * dx + dy * dy + dz * dz < 2.25) {
                        drop = true;
                    }
                }
            }
            if (!drop && StorageClusterMod.optimizeParticlesEnabled && im_stv0l$HEAVY_AMBIENT_PARTICLES.contains(type)) {
                drop = true;
            }
            if (!drop && StorageClusterMod.noBlockBreakParticlesEnabled && im_stv0l$BLOCK_BREAK_PARTICLES.contains(type)) {
                drop = true;
            }
            if (!drop && StorageClusterMod.noExplosionParticlesEnabled && im_stv0l$EXPLOSION_PARTICLES.contains(type)) {
                drop = true;
            }
        }
        Deque<Boolean> stack = im_stv0l$pendingDrops.get();
        if (stack.size() > 16) {
            stack.clear();
        }
        stack.addLast(drop);
    }

    @Inject(method = "createParticle", at = @At("RETURN"))
    private void im_stv0l$clearFilteredCreate(ParticleOptions options, double x, double y, double z, double xd, double yd, double zd, CallbackInfoReturnable<Particle> cir) {
        Deque<Boolean> stack = im_stv0l$pendingDrops.get();
        if (!stack.isEmpty()) {
            stack.removeLast();
        }
        if (stack.isEmpty()) {
            im_stv0l$pendingDrops.remove();
        }
    }

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void im_stv0l$filterAddedParticle(Particle particle, CallbackInfo ci) {
        if (particle == null) {
            ci.cancel();
            return;
        }
        Deque<Boolean> stack = im_stv0l$pendingDrops.get();
        if (!stack.isEmpty() && Boolean.TRUE.equals(stack.peekLast())) {
            ci.cancel();
            return;
        }
        if (StorageClusterMod.noExplosionParticlesEnabled
                && (particle instanceof FireworkParticles.Starter || particle instanceof FireworkParticles.OverlayParticle)) {
            ci.cancel();
            return;
        }
        if (StorageClusterMod.fpsStabilizerEnabled) {
            long now = System.currentTimeMillis();
            if (now - this.im_stv0l$windowStartMs >= 1000L) {
                this.im_stv0l$windowStartMs = now;
                this.im_stv0l$spawnedInWindow = 0;
            }
            if (++this.im_stv0l$spawnedInWindow > Math.max(20, StorageClusterMod.maxParticlesPerSec)) {
                ci.cancel();
            }
        }
    }
}
