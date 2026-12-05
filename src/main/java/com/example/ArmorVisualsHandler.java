package com.example;

import com.example.mixin.RenderTypeAccessor;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * Handles custom themed armor enchantment glints (Blue Whale, Emerald, Ruby, etc.)
 * and durability-based armor blinking (<=30% red, 30-60% orange, 60-100% green).
 */
public final class ArmorVisualsHandler {
    private static final int TEX_SIZE = 128;
    private static final RenderType[] CACHED_GLINT_TYPES = new RenderType[7];
    private static int cachedThemePrimary = 0;
    private static int cachedThemeAccent = 0;

    private ArmorVisualsHandler() {
    }

    public static String enchantStyleLabel() {
        return switch (StorageClusterMod.customArmorEnchantStyle) {
            case 1 -> "\u0421\u0438\u043d\u0438\u0439 \u043a\u0438\u0442";
            case 2 -> "\u0418\u0437\u0443\u043c\u0440\u0443\u0434";
            case 3 -> "\u0420\u0443\u0431\u0438\u043d";
            case 4 -> "\u0417\u043e\u043b\u043e\u0442\u043e";
            case 5 -> "\u0410\u043c\u0435\u0442\u0438\u0441\u0442";
            case 6 -> "\u0426\u0432\u0435\u0442 \u0442\u0435\u043c\u044b";
            default -> "\u0412\u0430\u043d\u0438\u043b\u044c";
        };
    }

    public static void cycleEnchantStyle() {
        StorageClusterMod.customArmorEnchantStyle = (StorageClusterMod.customArmorEnchantStyle + 1) % 7;
        StorageClusterMod.saveConfig();
    }

    public static RenderType getCustomGlintRenderType() {
        if (!StorageClusterMod.customArmorEnchantEnabled || StorageClusterMod.customArmorEnchantStyle <= 0) {
            return null;
        }
        int style = Math.max(1, Math.min(6, StorageClusterMod.customArmorEnchantStyle));
        if (style == 6) {
            int p = ThemeManager.primaryArgb();
            int a = ThemeManager.accentArgb();
            if (CACHED_GLINT_TYPES[6] != null && p == cachedThemePrimary && a == cachedThemeAccent) {
                return CACHED_GLINT_TYPES[6];
            }
            cachedThemePrimary = p;
            cachedThemeAccent = a;
            CACHED_GLINT_TYPES[6] = createGlintType(style, p, a);
            return CACHED_GLINT_TYPES[6];
        }
        if (CACHED_GLINT_TYPES[style] == null) {
            int c1;
            int c2;
            switch (style) {
                case 2 -> { // Изумруд
                    c1 = 0xFF059669;
                    c2 = 0xFF4ADE80;
                }
                case 3 -> { // Рубин
                    c1 = 0xFFBE123C;
                    c2 = 0xFFFB7185;
                }
                case 4 -> { // Золото
                    c1 = 0xFFD97706;
                    c2 = 0xFFFDE047;
                }
                case 5 -> { // Аметист
                    c1 = 0xFF7E22CE;
                    c2 = 0xFFD8B4FE;
                }
                default -> { // Синий кит
                    c1 = 0xFF0284C7;
                    c2 = 0xFF38BDF8;
                }
            }
            CACHED_GLINT_TYPES[style] = createGlintType(style, c1, c2);
        }
        return CACHED_GLINT_TYPES[style];
    }

    private static RenderType createGlintType(int style, int c1, int c2) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getTextureManager() == null) {
            return null;
        }
        Identifier texId = Identifier.fromNamespaceAndPath("storage-cluster-finder", "custom_armor_glint_" + style);
        NativeImage img = buildGlintImage(c1, c2);
        DynamicTexture dyn = new DynamicTexture(() -> "stv0l_glint_" + style, img);
        mc.getTextureManager().register(texId, dyn);
        RenderSetup setup = RenderSetup.builder(RenderPipelines.GLINT)
                .withTexture("Sampler0", texId)
                .setTextureTransform(TextureTransform.ENTITY_GLINT_TEXTURING)
                .createRenderSetup();
        return RenderTypeAccessor.im_stv0l$create("stv0l_armor_glint_" + style, setup);
    }

    private static NativeImage buildGlintImage(int primaryArgb, int accentArgb) {
        NativeImage img = new NativeImage(TEX_SIZE, TEX_SIZE, false);
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                float u = (float) x / TEX_SIZE;
                float v = (float) y / TEX_SIZE;
                // Diagonal seamless crystal waves
                float diag1 = (float) Math.sin((u + v) * Math.PI * 6.0);
                float diag2 = (float) Math.sin((u * 2.0 - v) * Math.PI * 4.0);
                float shimmer = 0.5f + 0.5f * (diag1 * 0.65f + diag2 * 0.35f);
                float band = (float) Math.pow(Math.max(0.0f, shimmer), 2.1);

                // Sparkle highlights
                float cellX = (x % 32) / 32.0f - 0.5f;
                float cellY = (y % 32) / 32.0f - 0.5f;
                float star = Math.max(0.0f, 1.0f - (float) Math.sqrt(cellX * cellX + cellY * cellY) * 3.8f);
                float mix = Mth.clamp(band * 0.85f + star * 0.35f, 0.0f, 1.0f);

                int baseCol = ThemeManager.lerpArgb(primaryArgb, accentArgb, shimmer);
                int r = Math.min(255, Math.round(ThemeManager.red(baseCol) * (0.55f + 0.75f * mix)));
                int g = Math.min(255, Math.round(ThemeManager.green(baseCol) * (0.55f + 0.75f * mix)));
                int b = Math.min(255, Math.round(ThemeManager.blue(baseCol) * (0.55f + 0.75f * mix)));
                int argb = 0xFF000000 | (r << 16) | (g << 8) | b;
                img.setPixel(x, y, argb);
            }
        }
        return img;
    }

    public static int computeDurabilityBlinkTint(int originalColor, Object state, ItemStack stack) {
        if (!FeatureControlClient.isActive("armorblink", StorageClusterMod.armorDurabilityBlinkEnabled) || stack == null || stack.isEmpty() || !stack.isDamageableItem() || stack.getMaxDamage() <= 0) {
            return originalColor;
        }
        if (StorageClusterMod.armorDurabilityBlinkSelfOnly && state instanceof AvatarRenderState avatarState) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.player != null && avatarState.id != mc.player.getId()) {
                return originalColor;
            }
        }

        int max = stack.getMaxDamage();
        int rem = Math.max(0, max - stack.getDamageValue());
        int pct = Math.round((float) rem * 100.0f / (float) max);

        int statusColor;
        long periodMs;
        if (pct <= 30) {
            statusColor = 0xFFFF2424; // Red <= 30%
            periodMs = Math.round(360.0f / Math.max(0.5f, StorageClusterMod.armorDurabilityBlinkSpeed));
        } else if (pct <= 60) {
            statusColor = 0xFFFF8C1A; // Orange 30-60%
            periodMs = Math.round(620.0f / Math.max(0.5f, StorageClusterMod.armorDurabilityBlinkSpeed));
        } else {
            statusColor = 0xFF2EE865; // Green 60-100%
            periodMs = Math.round(980.0f / Math.max(0.5f, StorageClusterMod.armorDurabilityBlinkSpeed));
        }

        float phase = (float) (System.currentTimeMillis() % Math.max(120L, periodMs)) / (float) Math.max(120L, periodMs);
        float blink = 0.5f - 0.5f * (float) Math.cos(phase * Math.PI * 2.0);
        // Distinct pulse so color blink is clearly visible over netherite/diamond armor
        float strength = pct <= 30 ? (0.35f + 0.65f * blink) : (0.15f + 0.72f * blink);
        int base = originalColor == 0 ? 0xFFFFFFFF : originalColor;
        return ThemeManager.lerpArgb(base, statusColor, strength);
    }

    public static SubmitNodeCollector wrapCollector(SubmitNodeCollector original, EquipmentClientInfo.LayerType layerType, ItemStack stack) {
        if (original == null) {
            return null;
        }
        boolean isArmorBody = layerType == EquipmentClientInfo.LayerType.HUMANOID
                || layerType == EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS;
        if (!isArmorBody) {
            return original;
        }
        boolean needCustomGlint = FeatureControlClient.isActive("armorenchant", StorageClusterMod.customArmorEnchantEnabled)
                && StorageClusterMod.customArmorEnchantStyle > 0;
        boolean needDurabilityBlink = FeatureControlClient.isActive("armorblink", StorageClusterMod.armorDurabilityBlinkEnabled);
        if (!needCustomGlint && !needDurabilityBlink) {
            return original;
        }
        return new ArmorSubmitWrapper(original, original, stack);
    }

    private static final class ArmorSubmitWrapper implements SubmitNodeCollector {
        private final SubmitNodeCollector rootCollector;
        private final OrderedSubmitNodeCollector delegate;
        private final ItemStack stack;

        ArmorSubmitWrapper(SubmitNodeCollector rootCollector, OrderedSubmitNodeCollector delegate, ItemStack stack) {
            this.rootCollector = rootCollector;
            this.delegate = delegate;
            this.stack = stack;
        }

        @Override
        public OrderedSubmitNodeCollector order(int order) {
            OrderedSubmitNodeCollector ordered = this.rootCollector != null ? this.rootCollector.order(order) : this.delegate;
            return new ArmorSubmitWrapper(null, ordered, this.stack);
        }

        @Override
        public <S> void submitModel(Model<? super S> model, S state, PoseStack poseStack, RenderType renderType, int light, int overlay, int tintColor, TextureAtlasSprite sprite, int outlineColor, ModelFeatureRenderer.CrumblingOverlay crumbling) {
            if (renderType == RenderTypes.armorEntityGlint()) {
                RenderType customGlint = ArmorVisualsHandler.getCustomGlintRenderType();
                if (customGlint != null) {
                    renderType = customGlint;
                }
            } else if (sprite == null) {
                tintColor = ArmorVisualsHandler.computeDurabilityBlinkTint(tintColor, state, this.stack);
            }
            this.delegate.submitModel(model, state, poseStack, renderType, light, overlay, tintColor, sprite, outlineColor, crumbling);
        }

        @Override
        public void submitShadow(PoseStack poseStack, float radius, List<EntityRenderState.ShadowPiece> pieces) {
            this.delegate.submitShadow(poseStack, radius, pieces);
        }

        @Override
        public void submitNameTag(PoseStack poseStack, Vec3 offset, int yOffset, Component text, boolean seeThrough, int light, double distSq, CameraRenderState camState) {
            this.delegate.submitNameTag(poseStack, offset, yOffset, text, seeThrough, light, distSq, camState);
        }

        @Override
        public void submitText(PoseStack poseStack, float x, float y, FormattedCharSequence text, boolean shadow, Font.DisplayMode mode, int bgColor, int light, int color, int outlineColor) {
            this.delegate.submitText(poseStack, x, y, text, shadow, mode, bgColor, light, color, outlineColor);
        }

        @Override
        public void submitFlame(PoseStack poseStack, EntityRenderState state, Quaternionf rotation) {
            this.delegate.submitFlame(poseStack, state, rotation);
        }

        @Override
        public void submitLeash(PoseStack poseStack, EntityRenderState.LeashState state) {
            this.delegate.submitLeash(poseStack, state);
        }

        @Override
        public void submitModelPart(ModelPart part, PoseStack poseStack, RenderType renderType, int light, int overlay, TextureAtlasSprite sprite, boolean hasFoil, boolean tinted, int tintColor, ModelFeatureRenderer.CrumblingOverlay crumbling, int outlineColor) {
            this.delegate.submitModelPart(part, poseStack, renderType, light, overlay, sprite, hasFoil, tinted, tintColor, crumbling, outlineColor);
        }

        @Override
        public void submitBlock(PoseStack poseStack, BlockState state, int light, int overlay, int outlineColor) {
            this.delegate.submitBlock(poseStack, state, light, overlay, outlineColor);
        }

        @Override
        public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState state) {
            this.delegate.submitMovingBlock(poseStack, state);
        }

        @Override
        public void submitBlockModel(PoseStack poseStack, RenderType renderType, BlockStateModel model, float r, float g, float b, int light, int overlay, int outlineColor) {
            this.delegate.submitBlockModel(poseStack, renderType, model, r, g, b, light, overlay, outlineColor);
        }

        @Override
        public void submitItem(PoseStack poseStack, ItemDisplayContext ctx, int light, int overlay, int outlineColor, int[] tints, List<BakedQuad> quads, RenderType renderType, ItemStackRenderState.FoilType foilType) {
            this.delegate.submitItem(poseStack, ctx, light, overlay, outlineColor, tints, quads, renderType, foilType);
        }

        @Override
        public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, SubmitNodeCollector.CustomGeometryRenderer renderer) {
            this.delegate.submitCustomGeometry(poseStack, renderType, renderer);
        }

        @Override
        public void submitParticleGroup(SubmitNodeCollector.ParticleGroupRenderer renderer) {
            this.delegate.submitParticleGroup(renderer);
        }
    }
}
