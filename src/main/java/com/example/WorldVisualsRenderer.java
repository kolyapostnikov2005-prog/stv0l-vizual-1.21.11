/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.fabricmc.fabric.api.event.player.AttackEntityCallback
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.ShapeRenderer
 *  net.minecraft.client.renderer.rendertype.RenderTypes
 *  net.minecraft.client.renderer.state.BlockOutlineRenderState
 *  net.minecraft.core.BlockPos
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.phys.Vec3
 *  net.minecraft.world.phys.shapes.VoxelShape
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package com.example;

import com.example.PvpCombatTracker;
import com.example.StorageClusterMod;
import com.example.ThemeManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.BlockOutlineRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class WorldVisualsRenderer {
    private static final int MAX_AMBIENT = 180;
    private static final List<JumpCircle> JUMP_CIRCLES = new ArrayList<JumpCircle>();
    private static final Deque<TrailPoint> TRAIL_POINTS = new ArrayDeque<TrailPoint>();
    private static final List<HitParticle> HIT_PARTICLES = new ArrayList<HitParticle>();
    private static final List<AmbientParticle> AMBIENT_PARTICLES = new ArrayList<AmbientParticle>(180);
    private static final Random RANDOM = new Random();
    private static boolean wasOnGround = true;
    private static long lastHitSpawnMs = 0L;

    private WorldVisualsRenderer() {
    }

    public static void register() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && player == mc.player && level.isClientSide() && entity instanceof LivingEntity) {
                LivingEntity living = (LivingEntity)entity;
                if (!entity.isInvisibleTo(player)) {
                    long now;
                    PvpCombatTracker.onPlayerAttack(living);
                    if (FeatureControlClient.isActive("hitparticles", StorageClusterMod.hitParticlesEnabled) && (now = System.currentTimeMillis()) - lastHitSpawnMs > 35L) {
                        lastHitSpawnMs = now;
                        WorldVisualsRenderer.spawnHitParticles(entity);
                    }
                }
            }
            return InteractionResult.PASS;
        });
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, outline) -> {
            if (!FeatureControlClient.isActive("blockoverlay", StorageClusterMod.blockOverlayEnabled) || outline == null) {
                return true;
            }
            WorldVisualsRenderer.renderCustomBlockOverlay(context, outline);
            return false;
        });
        WorldRenderEvents.BEFORE_TRANSLUCENT.register(WorldVisualsRenderer::renderWorldCosmetics);
    }

    public static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            JUMP_CIRCLES.clear();
            TRAIL_POINTS.clear();
            HIT_PARTICLES.clear();
            wasOnGround = true;
            return;
        }
        long now = System.currentTimeMillis();
        boolean onGround = mc.player.onGround();
        if (FeatureControlClient.isActive("jumpcircles", StorageClusterMod.jumpCirclesEnabled) && wasOnGround && !onGround && mc.player.getDeltaMovement().y > 0.08) {
            JUMP_CIRCLES.add(new JumpCircle(mc.player.getX(), mc.player.getY() + 0.03, mc.player.getZ(), now));
            if (JUMP_CIRCLES.size() > 16) {
                JUMP_CIRCLES.remove(0);
            }
        }
        wasOnGround = onGround;
        long circleDurationMs = Math.round(900.0f / Math.max(0.4f, StorageClusterMod.jumpCircleSpeed));
        JUMP_CIRCLES.removeIf(c -> now - c.createdMs() > circleDurationMs);
        if (FeatureControlClient.isActive("trails", StorageClusterMod.trailsEnabled)) {
            TrailPoint last = TRAIL_POINTS.peekLast();
            double px = mc.player.getX();
            double py = mc.player.getY() + 0.08;
            double pz = mc.player.getZ();
            if (last == null) {
                TRAIL_POINTS.addLast(new TrailPoint(px, py, pz, now));
            } else {
                double dz;
                double dy;
                double dx = px - last.x();
                double distSq = dx * dx + (dy = py - last.y()) * dy + (dz = pz - last.z()) * dz;
                if (distSq > 0.0025) {
                    TRAIL_POINTS.addLast(new TrailPoint(px, py, pz, now));
                }
            }
            while (TRAIL_POINTS.size() > StorageClusterMod.trailsLength) {
                TRAIL_POINTS.removeFirst();
            }
            while (!TRAIL_POINTS.isEmpty() && now - TRAIL_POINTS.peekFirst().createdMs() > 1800L) {
                TRAIL_POINTS.removeFirst();
            }
        } else if (!TRAIL_POINTS.isEmpty()) {
            TRAIL_POINTS.clear();
        }
        if (!HIT_PARTICLES.isEmpty()) {
            Iterator<HitParticle> it = HIT_PARTICLES.iterator();
            while (it.hasNext()) {
                HitParticle p = it.next();
                if (now - p.createdMs > p.lifeMs) {
                    it.remove();
                    continue;
                }
                p.x += p.vx;
                p.y += p.vy;
                p.z += p.vz;
                p.vx *= 0.92;
                p.vy = p.vy * 0.92 - 0.004;
                p.vz *= 0.92;
                p.rot += p.rotSpeed;
            }
        }
        if (StorageClusterMod.worldParticlesEnabled) {
            WorldVisualsRenderer.tickAmbientParticles(mc);
        }
    }

    private static void spawnHitParticles(Entity target) {
        if (target == null) {
            return;
        }
        int count = Math.max(0, Math.min(64, StorageClusterMod.hitParticlesCount));
        float speedMul = StorageClusterMod.hitParticlesSpeed;
        double cx = target.getX();
        double cy = target.getY() + (double)target.getBbHeight() * 0.55;
        double cz = target.getZ();
        long now = System.currentTimeMillis();
        for (int i = 0; i < count; ++i) {
            HitParticle p = new HitParticle();
            p.x = cx + (RANDOM.nextDouble() - 0.5) * 0.35;
            p.y = cy + (RANDOM.nextDouble() - 0.5) * 0.35;
            p.z = cz + (RANDOM.nextDouble() - 0.5) * 0.35;
            double angle = RANDOM.nextDouble() * Math.PI * 2.0;
            double horiz = (0.04 + RANDOM.nextDouble() * 0.07) * (double)speedMul;
            p.vx = Math.cos(angle) * horiz;
            p.vy = (0.02 + RANDOM.nextDouble() * 0.08) * (double)speedMul;
            p.vz = Math.sin(angle) * horiz;
            p.createdMs = now;
            p.lifeMs = 450L + (long)RANDOM.nextInt(380);
            p.rot = RANDOM.nextFloat() * 6.28f;
            p.rotSpeed = (RANDOM.nextFloat() - 0.5f) * 0.35f;
            p.seed = RANDOM.nextFloat();
            HIT_PARTICLES.add(p);
        }
        while (HIT_PARTICLES.size() > 180) {
            HIT_PARTICLES.remove(0);
        }
    }

    private static void tickAmbientParticles(Minecraft mc) {
        int activeCount = Math.max(0, Math.min(180, StorageClusterMod.worldParticlesCount));
        double px = mc.player.getX();
        double py = mc.player.getY() + 1.2;
        double pz = mc.player.getZ();
        float speed = StorageClusterMod.worldParticlesSpeed;
        int style = StorageClusterMod.worldParticlesStyle;
        for (int i = 0; i < activeCount; ++i) {
            AmbientParticle p = AMBIENT_PARTICLES.get(i);
            double dx = p.x - px;
            double dy = p.y - py;
            double dz = p.z - pz;
            if (!p.initialized || dx * dx + dy * dy + dz * dz > 196.0) {
                p.x = px + (RANDOM.nextDouble() - 0.5) * 20.0;
                p.y = py + (RANDOM.nextDouble() - 0.5) * 11.0;
                p.z = pz + (RANDOM.nextDouble() - 0.5) * 20.0;
                p.vx = (RANDOM.nextDouble() - 0.5) * 0.015;
                p.vy = style == 1 ? -(0.018 + RANDOM.nextDouble() * 0.022) : 0.008 + RANDOM.nextDouble() * 0.02;
                p.vz = (RANDOM.nextDouble() - 0.5) * 0.015;
                p.phase = RANDOM.nextFloat() * 6.283f;
                p.sizeScale = 0.65f + RANDOM.nextFloat() * 0.7f;
                p.initialized = true;
            }
            p.phase += 0.05f;
            p.x += (p.vx + Math.sin(p.phase) * 0.008) * (double)speed;
            p.y += p.vy * (double)speed;
            p.z += (p.vz + Math.cos(p.phase) * 0.008) * (double)speed;
        }
    }

    private static void renderCustomBlockOverlay(WorldRenderContext context, BlockOutlineRenderState outline) {
        int baseColor;
        PoseStack poseStack = context.matrices();
        MultiBufferSource consumers = context.consumers();
        if (poseStack == null || consumers == null || outline == null || outline.pos() == null || outline.shape() == null
                || context.worldState() == null || context.worldState().cameraRenderState == null) {
            return;
        }
        Vec3 camPos = context.worldState().cameraRenderState.pos;
        if (camPos == null) {
            return;
        }
        BlockPos pos = outline.pos();
        double ox = (double)pos.getX() - camPos.x;
        double oy = (double)pos.getY() - camPos.y;
        double oz = (double)pos.getZ() - camPos.z;
        int n = baseColor = StorageClusterMod.blockOverlayPulse ? ThemeManager.animatedGradientArgb(0.0f) : ThemeManager.accentArgb();
        if (StorageClusterMod.blockOverlayFill) {
            int fillAlpha = Math.round(StorageClusterMod.blockOverlayFillAlpha * 255.0f);
            int fillColor = ThemeManager.withAlpha(baseColor, fillAlpha);
            int r = ThemeManager.red(fillColor);
            int g = ThemeManager.green(fillColor);
            int b = ThemeManager.blue(fillColor);
            int a = fillColor >>> 24 & 0xFF;
            VertexConsumer vc = consumers.getBuffer(RenderTypes.debugQuads());
            Matrix4f mat = poseStack.last().pose();
            outline.shape().forAllBoxes((x1, y1, z1, x2, y2, z2) -> WorldVisualsRenderer.emitFilledBox(vc, mat, (float)(ox + x1 - 0.0015), (float)(oy + y1 - 0.0015), (float)(oz + z1 - 0.0015), (float)(ox + x2 + 0.0015), (float)(oy + y2 + 0.0015), (float)(oz + z2 + 0.0015), r, g, b, a));
        }
        VertexConsumer lineVc = consumers.getBuffer(RenderTypes.lines());
        int lineColor = ThemeManager.withAlpha(baseColor, 235);
        ShapeRenderer.renderShape((PoseStack)poseStack, (VertexConsumer)lineVc, (VoxelShape)outline.shape(), (double)ox, (double)oy, (double)oz, (int)lineColor, (float)2.5f);
    }

    private static void renderWorldCosmetics(WorldRenderContext context) {
        boolean hasWork;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        PoseStack poseStack = context.matrices();
        MultiBufferSource consumers = context.consumers();
        if (poseStack == null || consumers == null) {
            return;
        }
        Vec3 camPos = context.worldState().cameraRenderState.pos;
        Quaternionf camOri = context.worldState().cameraRenderState.orientation;
        long now = System.currentTimeMillis();
        boolean firstPerson = mc.options.getCameraType().isFirstPerson();
        boolean showCircles = !JUMP_CIRCLES.isEmpty() && !FeatureControlClient.isBlocked("jumpcircles");
        boolean showTrails = FeatureControlClient.isActive("trails", StorageClusterMod.trailsEnabled) && !(firstPerson && StorageClusterMod.trailsOnlyThirdPerson) && TRAIL_POINTS.size() >= 2;
        boolean showOrbits = FeatureControlClient.isActive("orbitcrystals", StorageClusterMod.orbitCrystalsEnabled) && !firstPerson;
        boolean showHalo = FeatureControlClient.isActive("halo", StorageClusterMod.haloEnabled) && !firstPerson;
        boolean showFeet = FeatureControlClient.isActive("feetaura", StorageClusterMod.feetAuraEnabled) && !firstPerson;
        boolean showHits = !HIT_PARTICLES.isEmpty() && !FeatureControlClient.isBlocked("hitparticles");
        boolean showWorld = FeatureControlClient.isActive("worldparticles", StorageClusterMod.worldParticlesEnabled);
        hasWork = showCircles || showTrails || showOrbits || showHalo || showFeet || showHits || showWorld;
        if (!hasWork) {
            return;
        }
        VertexConsumer vc = consumers.getBuffer(RenderTypes.debugQuads());
        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
        Matrix4f mat = poseStack.last().pose();
        if (showCircles) {
            WorldVisualsRenderer.renderJumpCircles(vc, mat, now);
        }
        if (showTrails) {
            WorldVisualsRenderer.renderPlayerTrails(vc, mat);
        }
        if (showOrbits) {
            WorldVisualsRenderer.renderOrbitCrystals(vc, mat, mc, now);
        }
        if (showHalo) {
            WorldVisualsRenderer.renderWhaleHalo(vc, mat, mc, now);
        }
        if (showFeet) {
            WorldVisualsRenderer.renderFeetAura(vc, mat, mc, now);
        }
        if (showHits) {
            WorldVisualsRenderer.renderHitParticles(vc, mat, camOri, now);
        }
        if (showWorld) {
            WorldVisualsRenderer.renderAmbientParticles(vc, mat, camOri);
        }
        poseStack.popPose();
    }

    private static void renderJumpCircles(VertexConsumer vc, Matrix4f mat, long now) {
        long durationMs = Math.round(900.0f / Math.max(0.4f, StorageClusterMod.jumpCircleSpeed));
        int style = StorageClusterMod.jumpCircleStyle;
        int segments = style == 2 ? 6 : 36;
        float maxRadius = StorageClusterMod.jumpCircleRadius;
        float thickness = StorageClusterMod.jumpCircleThickness;
        for (JumpCircle circle : JUMP_CIRCLES) {
            float progress = Mth.clamp((float)((float)(now - circle.createdMs()) / (float)durationMs), (float)0.0f, (float)1.0f);
            float eased = 1.0f - (1.0f - progress) * (1.0f - progress);
            float alphaFactor = progress < 0.2f ? progress / 0.2f : 1.0f - (progress - 0.2f) / 0.8f;
            int baseAlpha = Math.max(0, Math.min(230, Math.round(220.0f * alphaFactor)));
            float rOuter = 0.22f + maxRadius * eased;
            float rInner = Math.max(0.05f, rOuter - thickness);
            float rotOffset = style == 2 ? (float)(now % 4000L) / 4000.0f * ((float)Math.PI * 2) : 0.0f;
            WorldVisualsRenderer.drawRing(vc, mat, (float)circle.x(), (float)circle.y(), (float)circle.z(), rInner, rOuter, segments, rotOffset, style == 3, baseAlpha);
            if (style != 1 || !(progress > 0.15f)) continue;
            float p2 = Mth.clamp((float)((progress - 0.15f) / 0.85f), (float)0.0f, (float)1.0f);
            float r2Outer = 0.16f + maxRadius * 0.78f * p2;
            float r2Inner = Math.max(0.04f, r2Outer - thickness * 0.75f);
            WorldVisualsRenderer.drawRing(vc, mat, (float)circle.x(), (float)circle.y() + 0.015f, (float)circle.z(), r2Inner, r2Outer, segments, rotOffset, true, Math.round((float)baseAlpha * 0.75f));
        }
    }

    private static void drawRing(VertexConsumer vc, Matrix4f mat, float cx, float cy, float cz, float rInner, float rOuter, int segments, float rotOffset, boolean gradient, int alpha) {
        int c1 = ThemeManager.primaryArgb();
        int c2 = ThemeManager.accentArgb();
        for (int i = 0; i < segments; ++i) {
            float t1 = (float)i / (float)segments;
            float t2 = (float)(i + 1) / (float)segments;
            double a1 = (double)rotOffset + Math.PI * 2 * (double)t1;
            double a2 = (double)rotOffset + Math.PI * 2 * (double)t2;
            float cos1 = (float)Math.cos(a1);
            float sin1 = (float)Math.sin(a1);
            float cos2 = (float)Math.cos(a2);
            float sin2 = (float)Math.sin(a2);
            int col1 = gradient ? ThemeManager.lerpArgb(c1, c2, 0.5f + 0.5f * cos1) : c2;
            int col2 = gradient ? ThemeManager.lerpArgb(c1, c2, 0.5f + 0.5f * cos2) : c2;
            vc.addVertex((Matrix4fc)mat, cx + cos1 * rInner, cy, cz + sin1 * rInner).setColor(ThemeManager.red(c1), ThemeManager.green(c1), ThemeManager.blue(c1), alpha / 3);
            vc.addVertex((Matrix4fc)mat, cx + cos1 * rOuter, cy, cz + sin1 * rOuter).setColor(ThemeManager.red(col1), ThemeManager.green(col1), ThemeManager.blue(col1), alpha);
            vc.addVertex((Matrix4fc)mat, cx + cos2 * rOuter, cy, cz + sin2 * rOuter).setColor(ThemeManager.red(col2), ThemeManager.green(col2), ThemeManager.blue(col2), alpha);
            vc.addVertex((Matrix4fc)mat, cx + cos2 * rInner, cy, cz + sin2 * rInner).setColor(ThemeManager.red(c1), ThemeManager.green(c1), ThemeManager.blue(c1), alpha / 3);
        }
    }

    private static void renderPlayerTrails(VertexConsumer vc, Matrix4f mat) {
        int count = TRAIL_POINTS.size();
        TrailPoint prev = null;
        int idx = 0;
        float h = StorageClusterMod.trailsHeight;
        int maxAlpha = Math.round(StorageClusterMod.trailsAlpha * 200.0f);
        for (TrailPoint curr : TRAIL_POINTS) {
            if (prev != null) {
                float t0 = (float)(idx - 1) / (float)Math.max(1, count - 1);
                float t1 = (float)idx / (float)Math.max(1, count - 1);
                int a0 = Math.round((float)maxAlpha * t0);
                int a1 = Math.round((float)maxAlpha * t1);
                int c0 = ThemeManager.lerpArgb(ThemeManager.primaryArgb(), ThemeManager.accentArgb(), t0);
                int c1 = ThemeManager.lerpArgb(ThemeManager.primaryArgb(), ThemeManager.accentArgb(), t1);
                float x0 = (float)prev.x();
                float y0 = (float)prev.y();
                float z0 = (float)prev.z();
                float x1 = (float)curr.x();
                float y1 = (float)curr.y();
                float z1 = (float)curr.z();
                vc.addVertex((Matrix4fc)mat, x0, y0, z0).setColor(ThemeManager.red(c0), ThemeManager.green(c0), ThemeManager.blue(c0), a0);
                vc.addVertex((Matrix4fc)mat, x0, y0 + h, z0).setColor(ThemeManager.red(c0), ThemeManager.green(c0), ThemeManager.blue(c0), a0 / 4);
                vc.addVertex((Matrix4fc)mat, x1, y1 + h, z1).setColor(ThemeManager.red(c1), ThemeManager.green(c1), ThemeManager.blue(c1), a1 / 4);
                vc.addVertex((Matrix4fc)mat, x1, y1, z1).setColor(ThemeManager.red(c1), ThemeManager.green(c1), ThemeManager.blue(c1), a1);
            }
            prev = curr;
            ++idx;
        }
    }

    private static void renderOrbitCrystals(VertexConsumer vc, Matrix4f mat, Minecraft mc, long now) {
        Vec3 pPos = mc.player.getPosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(true));
        int count = StorageClusterMod.orbitCrystalsCount;
        float radius = StorageClusterMod.orbitCrystalsRadius;
        float speed = StorageClusterMod.orbitCrystalsSpeed;
        double baseAngle = (double)now / 1000.0 * (double)speed * 1.8;
        int cTop = ThemeManager.accentArgb();
        int cMid = ThemeManager.primaryArgb();
        for (int i = 0; i < count; ++i) {
            double ang = baseAngle + Math.PI * 2 * (double)i / (double)count;
            float cx = (float)(pPos.x + Math.cos(ang) * (double)radius);
            float cz = (float)(pPos.z + Math.sin(ang) * (double)radius);
            float cy = (float)(pPos.y + 1.15 + Math.sin(ang * 2.0 + (double)i) * 0.16);
            WorldVisualsRenderer.emitOctahedron(vc, mat, cx, cy, cz, 0.085f, 0.15f, cTop, cMid, 210);
        }
    }

    private static void renderWhaleHalo(VertexConsumer vc, Matrix4f mat, Minecraft mc, long now) {
        Vec3 pPos = mc.player.getPosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(true));
        float cx = (float)pPos.x;
        float cy = (float)(pPos.y + (double)mc.player.getBbHeight() + (double)StorageClusterMod.haloHeight + Math.sin((double)now / 420.0) * 0.03);
        float cz = (float)pPos.z;
        float radius = StorageClusterMod.haloRadius;
        float rot = (float)((double)now / 1000.0 * (double)StorageClusterMod.haloSpeed * 1.6);
        WorldVisualsRenderer.drawRing(vc, mat, cx, cy, cz, Math.max(0.1f, radius - 0.065f), radius, 28, rot, true, 215);
        WorldVisualsRenderer.drawRing(vc, mat, cx, cy + 0.035f, cz, Math.max(0.06f, radius * 0.65f - 0.04f), radius * 0.65f, 20, -rot * 1.4f, true, 165);
    }

    private static void renderFeetAura(VertexConsumer vc, Matrix4f mat, Minecraft mc, long now) {
        Vec3 pPos = mc.player.getPosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(true));
        float cx = (float)pPos.x;
        float cy = (float)(pPos.y + 0.025);
        float cz = (float)pPos.z;
        float radius = StorageClusterMod.feetAuraRadius;
        float rot = (float)((double)now / 1000.0 * (double)StorageClusterMod.feetAuraSpeed * 1.4);
        int style = StorageClusterMod.feetAuraStyle;
        if (style == 1) {
            WorldVisualsRenderer.drawRing(vc, mat, cx, cy, cz, Math.max(0.05f, radius - 0.07f), Math.max(0.08f, radius), 3, rot, true, 195);
            WorldVisualsRenderer.drawRing(vc, mat, cx, cy + 0.01f, cz, Math.max(0.05f, radius - 0.07f), Math.max(0.08f, radius), 3, rot + (float)Math.PI, true, 195);
            WorldVisualsRenderer.drawRing(vc, mat, cx, cy + 0.005f, cz, Math.max(0.05f, radius * 0.96f), Math.max(0.08f, radius * 1.02f), 28, -rot, false, 120);
        } else if (style == 2) {
            WorldVisualsRenderer.drawRing(vc, mat, cx, cy, cz, Math.max(0.1f, radius - 0.08f), radius, 32, rot, true, 195);
            WorldVisualsRenderer.drawRing(vc, mat, cx, cy + 0.01f, cz, Math.max(0.06f, radius * 0.62f - 0.05f), radius * 0.62f, 24, -rot * 1.5f, true, 165);
        } else {
            WorldVisualsRenderer.drawRing(vc, mat, cx, cy, cz, Math.max(0.1f, radius - 0.075f), radius, 32, rot, true, 185);
            WorldVisualsRenderer.drawRing(vc, mat, cx, cy + 0.01f, cz, Math.max(0.08f, radius * 0.72f - 0.055f), radius * 0.72f, 6, -rot * 1.2f, true, 210);
        }
    }

    private static void emitOctahedron(VertexConsumer vc, Matrix4f mat, float cx, float cy, float cz, float r, float h, int cTop, int cMid, int alpha) {
        float[] px = new float[]{r, 0.0f, -r, 0.0f};
        float[] pz = new float[]{0.0f, r, 0.0f, -r};
        int rt = ThemeManager.red(cTop);
        int gt = ThemeManager.green(cTop);
        int bt = ThemeManager.blue(cTop);
        int rm = ThemeManager.red(cMid);
        int gm = ThemeManager.green(cMid);
        int bm = ThemeManager.blue(cMid);
        for (int i = 0; i < 4; ++i) {
            int n = (i + 1) % 4;
            vc.addVertex((Matrix4fc)mat, cx, cy + h, cz).setColor(rt, gt, bt, alpha);
            vc.addVertex((Matrix4fc)mat, cx, cy + h, cz).setColor(rt, gt, bt, alpha);
            vc.addVertex((Matrix4fc)mat, cx + px[n], cy, cz + pz[n]).setColor(rm, gm, bm, alpha);
            vc.addVertex((Matrix4fc)mat, cx + px[i], cy, cz + pz[i]).setColor(rm, gm, bm, alpha);
            vc.addVertex((Matrix4fc)mat, cx, cy - h, cz).setColor(rm, gm, bm, alpha);
            vc.addVertex((Matrix4fc)mat, cx, cy - h, cz).setColor(rm, gm, bm, alpha);
            vc.addVertex((Matrix4fc)mat, cx + px[i], cy, cz + pz[i]).setColor(rt, gt, bt, alpha);
            vc.addVertex((Matrix4fc)mat, cx + px[n], cy, cz + pz[n]).setColor(rt, gt, bt, alpha);
        }
    }

    private static void renderHitParticles(VertexConsumer vc, Matrix4f mat, Quaternionf camOri, long now) {
        Vector3f right = new Vector3f(1.0f, 0.0f, 0.0f).rotate((Quaternionfc)camOri);
        Vector3f up = new Vector3f(0.0f, 1.0f, 0.0f).rotate((Quaternionfc)camOri);
        int style = StorageClusterMod.hitParticlesStyle;
        float sizeMul = StorageClusterMod.hitParticlesSize;
        for (HitParticle p : HIT_PARTICLES) {
            float lifeProgress = Mth.clamp((float)((float)(now - p.createdMs) / (float)p.lifeMs), (float)0.0f, (float)1.0f);
            float fade = 1.0f - lifeProgress;
            int alpha = Math.max(0, Math.min(255, Math.round(240.0f * fade)));
            int color = ThemeManager.lerpArgb(ThemeManager.accentArgb(), ThemeManager.primaryArgb(), p.seed);
            float radius = (style == 3 ? 0.065f : 0.085f) * sizeMul * (0.45f + 0.55f * fade);
            WorldVisualsRenderer.emitBillboardQuad(vc, mat, (float)p.x, (float)p.y, (float)p.z, right, up, radius, p.rot, style == 1, color, alpha);
        }
    }

    private static void renderAmbientParticles(VertexConsumer vc, Matrix4f mat, Quaternionf camOri) {
        Vector3f right = new Vector3f(1.0f, 0.0f, 0.0f).rotate((Quaternionfc)camOri);
        Vector3f up = new Vector3f(0.0f, 1.0f, 0.0f).rotate((Quaternionfc)camOri);
        int activeCount = Math.max(0, Math.min(180, StorageClusterMod.worldParticlesCount));
        int style = StorageClusterMod.worldParticlesStyle;
        float baseSize = 0.055f * StorageClusterMod.worldParticlesSize;
        for (int i = 0; i < activeCount; ++i) {
            AmbientParticle p = AMBIENT_PARTICLES.get(i);
            if (!p.initialized) continue;
            float pulse = 0.5f + 0.5f * (float)Math.sin(p.phase);
            int color = switch (style) {
                case 1 -> -2034946;
                case 2 -> ThemeManager.accentArgb();
                case 3 -> ThemeManager.lerpArgb(-1, ThemeManager.accentArgb(), pulse);
                default -> ThemeManager.lerpArgb(ThemeManager.primaryArgb(), ThemeManager.accentArgb(), pulse);
            };
            int alpha = Math.round(135.0f + 85.0f * pulse);
            WorldVisualsRenderer.emitBillboardQuad(vc, mat, (float)p.x, (float)p.y, (float)p.z, right, up, baseSize * p.sizeScale, p.phase * 0.5f, style == 3, color, alpha);
        }
    }

    private static void emitBillboardQuad(VertexConsumer vc, Matrix4f mat, float cx, float cy, float cz, Vector3f right, Vector3f up, float radius, float angle, boolean diamond, int color, int alpha) {
        float cos = (float)Math.cos(angle);
        float sin = (float)Math.sin(angle);
        int r = ThemeManager.red(color);
        int g = ThemeManager.green(color);
        int b = ThemeManager.blue(color);
        float rx = (right.x * cos + up.x * sin) * radius;
        float ry = (right.y * cos + up.y * sin) * radius;
        float rz = (right.z * cos + up.z * sin) * radius;
        float ux = (up.x * cos - right.x * sin) * radius;
        float uy = (up.y * cos - right.y * sin) * radius;
        float uz = (up.z * cos - right.z * sin) * radius;
        if (diamond) {
            vc.addVertex((Matrix4fc)mat, cx + ux * 1.25f, cy + uy * 1.25f, cz + uz * 1.25f).setColor(r, g, b, alpha);
            vc.addVertex((Matrix4fc)mat, cx + rx, cy + ry, cz + rz).setColor(r, g, b, alpha);
            vc.addVertex((Matrix4fc)mat, cx - ux * 1.25f, cy - uy * 1.25f, cz - uz * 1.25f).setColor(r, g, b, alpha);
            vc.addVertex((Matrix4fc)mat, cx - rx, cy - ry, cz - rz).setColor(r, g, b, alpha);
        } else {
            vc.addVertex((Matrix4fc)mat, cx - rx - ux, cy - ry - uy, cz - rz - uz).setColor(r, g, b, alpha);
            vc.addVertex((Matrix4fc)mat, cx - rx + ux, cy - ry + uy, cz - rz + uz).setColor(r, g, b, alpha);
            vc.addVertex((Matrix4fc)mat, cx + rx + ux, cy + ry + uy, cz + rz + uz).setColor(r, g, b, alpha);
            vc.addVertex((Matrix4fc)mat, cx + rx - ux, cy + ry - uy, cz + rz - uz).setColor(r, g, b, alpha);
        }
    }

    private static void emitFilledBox(VertexConsumer vc, Matrix4f mat, float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int b, int a) {
        vc.addVertex((Matrix4fc)mat, x1, y1, z1).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x2, y1, z1).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x2, y1, z2).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x1, y1, z2).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x1, y2, z1).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x1, y2, z2).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x2, y2, z2).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x2, y2, z1).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x1, y1, z1).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x1, y2, z1).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x2, y2, z1).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x2, y1, z1).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x1, y1, z2).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x2, y1, z2).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x2, y2, z2).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x1, y2, z2).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x1, y1, z1).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x1, y1, z2).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x1, y2, z2).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x1, y2, z1).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x2, y1, z1).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x2, y2, z1).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x2, y2, z2).setColor(r, g, b, a);
        vc.addVertex((Matrix4fc)mat, x2, y1, z2).setColor(r, g, b, a);
    }

    static {
        for (int i = 0; i < 180; ++i) {
            AMBIENT_PARTICLES.add(new AmbientParticle());
        }
    }

    private record JumpCircle(double x, double y, double z, long createdMs) {
    }

    private record TrailPoint(double x, double y, double z, long createdMs) {
    }

    private static final class HitParticle {
        double x;
        double y;
        double z;
        double vx;
        double vy;
        double vz;
        long createdMs;
        long lifeMs;
        float rot;
        float rotSpeed;
        float seed;

        private HitParticle() {
        }
    }

    private static final class AmbientParticle {
        double x;
        double y;
        double z;
        double vx;
        double vy;
        double vz;
        float phase;
        float sizeScale;
        boolean initialized;

        private AmbientParticle() {
        }
    }
}

