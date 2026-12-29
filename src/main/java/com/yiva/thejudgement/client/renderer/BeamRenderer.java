package com.yiva.thejudgement.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yiva.thejudgement.Config;
import com.yiva.thejudgement.entity.BeamEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class BeamRenderer extends EntityRenderer<BeamEntity> {

    private static final ResourceLocation BEAM_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/abyss_laser_beam_single.png");

    private static final ResourceLocation[] RIFT_GROW = {
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/rift/dimensional_rift_grow_0.png"),
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/rift/dimensional_rift_grow_1.png"),
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/rift/dimensional_rift_grow_2.png"),
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/rift/dimensional_rift_grow_3.png")
    };
    private static final ResourceLocation[] RIFT_IDLE = {
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/rift/dimensional_rift_idle1.png"),
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/rift/dimensional_rift_idle2.png"),
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/rift/dimensional_rift_idle3.png"),
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/rift/dimensional_rift_idle4.png")
    };
    private static final ResourceLocation[] PORTAL_GROW = {
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/portal/abyss_portal_grow_0.png"),
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/portal/abyss_portal_grow_1.png"),
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/portal/abyss_portal_grow_2.png"),
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/portal/abyss_portal_grow_3.png"),
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/portal/abyss_portal_grow_4.png"),
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/portal/abyss_portal_grow_5.png"),
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/portal/abyss_portal_grow_6.png"),
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/portal/abyss_portal_grow_7.png")
    };
    private static final ResourceLocation[] PORTAL_IDLE = {
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/portal/abyss_portal_idle_0.png"),
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/portal/abyss_portal_idle_1.png"),
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/portal/abyss_portal_idle_2.png"),
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/portal/abyss_portal_idle_3.png")
    };
    private static final ResourceLocation AIM_MARKER_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("thejudgement", "textures/entity/aim_marker.png");

    private static final float RIFT_RADIUS = 15.0f;
    private static final float PORTAL_RADIUS = 8.0f;
    private static final float AIM_MARKER_RADIUS = 3f;
    private static final double RIFT_HEIGHT_OFFSET = 0.02;
    private static final double PORTAL_HEIGHT_OFFSET = 0.04;

    private static final int RIFT_GROW_INTERVAL = 12;
    private static final int RIFT_IDLE_INTERVAL = 3;
    private static final int PORTAL_IDLE_INTERVAL = 3;

    public BeamRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(BeamEntity entity) {
        return BEAM_TEXTURE;
    }

    @Override
    public void render(BeamEntity entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        Vec3 center = entity.position();

        BeamEntity.Phase currentPhase = entity.getPhase();

        int fullBright = LightTexture.FULL_BRIGHT;

        switch (currentPhase) {
            case CHARGING, CHARGED_WAIT:
                renderRiftGrow(entity, center, partialTicks, poseStack, buffer, fullBright);
                renderAimMarker(entity, center, partialTicks, poseStack, buffer, fullBright);
                break;
            case FIRING:
                renderRiftIdle(entity, center, partialTicks, poseStack, buffer, fullBright);
                renderPortalIdle(entity, center, partialTicks, poseStack, buffer, fullBright);
                break;
            case DISSIPATING:
                renderRiftReverseGrow(entity, center, partialTicks, poseStack, buffer, fullBright);
                renderPortalReverseGrow(entity, center, partialTicks, poseStack, buffer, fullBright);
                break;
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private void renderRiftGrow(BeamEntity entity, Vec3 center, float partialTicks,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        int totalTicks = entity.getTotalLifeTicks();
        int idx = Math.min(totalTicks / RIFT_GROW_INTERVAL, 3);
        ResourceLocation tex = RIFT_GROW[idx];
        renderHorizontalQuad(poseStack, buffer, entity, center,
                getRiftOffset(entity, center) + RIFT_HEIGHT_OFFSET,
                RIFT_RADIUS, tex, packedLight, 1.0f, false);
    }

    private void renderRiftIdle(BeamEntity entity, Vec3 center, float partialTicks,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        int totalTicks = entity.getTotalLifeTicks();
        int idx = (totalTicks / RIFT_IDLE_INTERVAL) % 4;
        ResourceLocation tex = RIFT_IDLE[idx];
        renderHorizontalQuad(poseStack, buffer, entity, center,
                getRiftOffset(entity, center) + RIFT_HEIGHT_OFFSET,
                RIFT_RADIUS, tex, packedLight, 1.0f, false);
    }

    private void renderRiftReverseGrow(BeamEntity entity, Vec3 center, float partialTicks,
                                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        int phaseTicks = entity.getPhaseTimer();
        int totalFrames = RIFT_GROW.length;
        int duration = (int) (Config.getDissipateTime() * 20);
        int progress = Math.min(phaseTicks, duration);
        int idx = totalFrames - 1 - (progress * totalFrames / duration);
        idx = Math.max(0, Math.min(totalFrames - 1, idx));
        ResourceLocation tex = RIFT_GROW[idx];
        renderHorizontalQuad(poseStack, buffer, entity, center,
                getRiftOffset(entity, center) + RIFT_HEIGHT_OFFSET,
                RIFT_RADIUS, tex, packedLight, 1.0f, false);
    }

    private void renderPortalIdle(BeamEntity entity, Vec3 center, float partialTicks,
                                  PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        int phaseTicks = entity.getPhaseTimer();
        int idx = (phaseTicks / PORTAL_IDLE_INTERVAL) % 4;
        ResourceLocation tex = PORTAL_IDLE[idx];
        renderHorizontalQuad(poseStack, buffer, entity, center,
                getRiftOffset(entity, center) + PORTAL_HEIGHT_OFFSET,
                PORTAL_RADIUS, tex, packedLight, 1.0f, true);
    }

    private void renderPortalReverseGrow(BeamEntity entity, Vec3 center, float partialTicks,
                                         PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        int phaseTicks = entity.getPhaseTimer();
        int totalFrames = PORTAL_GROW.length;
        int duration = (int) (Config.getDissipateTime() * 20);
        int progress = Math.min(phaseTicks, duration);
        int idx = totalFrames - 1 - (progress * totalFrames / duration);
        idx = Math.max(0, Math.min(totalFrames - 1, idx));
        ResourceLocation tex = PORTAL_GROW[idx];
        renderHorizontalQuad(poseStack, buffer, entity, center,
                getRiftOffset(entity, center) + PORTAL_HEIGHT_OFFSET,
                PORTAL_RADIUS, tex, packedLight, 1.0f, true);
    }

    private double getRiftOffset(BeamEntity entity, Vec3 center) {
        return entity.getRiftY() - center.y;
    }

    private void renderAimMarker(BeamEntity entity, Vec3 center, float partialTicks,
                                 PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        renderHorizontalQuad(poseStack, buffer, entity, center, 0, AIM_MARKER_RADIUS,
                AIM_MARKER_TEXTURE, packedLight, 0.5f, false);
    }

    private void renderHorizontalQuad(PoseStack poseStack, MultiBufferSource buffer,
                                      BeamEntity entity, Vec3 center, double yOffset, float size,
                                      ResourceLocation texture, int packedLight, float alpha, boolean spin) {
        if (center == null || texture == null) return;

        poseStack.pushPose();
        poseStack.translate(center.x - entity.getX(), center.y - entity.getY() + yOffset, center.z - entity.getZ());

        // 只有 spin 为 true 时才旋转
        if (spin) {
            float rot = (entity.getTotalLifeTicks() * 1.5f) % 360;
            poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(rot));
        }

        RenderType renderType = RenderType.entityTranslucent(texture);
        VertexConsumer consumer = buffer.getBuffer(renderType);
        Matrix4f pose = poseStack.last().pose();
        float half = size;

        consumer.addVertex(pose, -half, 0, -half)
                .setColor(1f, 1f, 1f, alpha)
                .setUv(0, 0)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(0, 1, 0);
        consumer.addVertex(pose, half, 0, -half)
                .setColor(1f, 1f, 1f, alpha)
                .setUv(1, 0)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(0, 1, 0);
        consumer.addVertex(pose, half, 0, half)
                .setColor(1f, 1f, 1f, alpha)
                .setUv(1, 1)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(0, 1, 0);
        consumer.addVertex(pose, -half, 0, half)
                .setColor(1f, 1f, 1f, alpha)
                .setUv(0, 1)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(0, 1, 0);

        poseStack.popPose();
    }
}
