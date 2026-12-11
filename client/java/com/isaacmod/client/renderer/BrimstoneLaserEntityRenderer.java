package com.isaacmod.client.renderer;

import com.isaacmod.IsaacMod;
import com.isaacmod.entity.BrimstoneLaserEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public class BrimstoneLaserEntityRenderer extends EntityRenderer<BrimstoneLaserEntity, BrimstoneLaserRenderState> {
    private static final Identifier BEAM_TEX = Identifier.of(IsaacMod.MOD_ID, "textures/entity/brimstone_beam.png");

    public BrimstoneLaserEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public BrimstoneLaserRenderState createRenderState() {
        return new BrimstoneLaserRenderState();
    }

    @Override
    public void updateRenderState(BrimstoneLaserEntity entity, BrimstoneLaserRenderState state, float tickDelta) {
        super.updateRenderState(entity, state, tickDelta);
        Vec3d start = new Vec3d(entity.getX(), entity.getY(), entity.getZ());
        state.deltaEnd = entity.getEndPos().subtract(start);
        state.mode = entity.getMode();
        state.thickness = entity.getThickness();
        state.lifeProgress = Math.min(1.0f, (entity.age + tickDelta) / Math.max(1.0f, entity.getMaxLife()));
    }

    @Override
    public void render(BrimstoneLaserRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
        super.render(state, matrices, queue, cameraState);

        Vec3d dir = state.deltaEnd;
        if (dir.lengthSquared() < 0.01) return;

        Vec3d norm = dir.normalize();
        Vec3d up = Math.abs(norm.y) > 0.9 ? new Vec3d(1, 0, 0) : new Vec3d(0, 1, 0);
        Vec3d side1 = norm.crossProduct(up).normalize();
        Vec3d side2 = norm.crossProduct(side1).normalize();

        float fade = 1.0f - (state.lifeProgress * state.lifeProgress);
        float pulse = 1.0f + 0.12f * (float) Math.sin(state.age * 1.8f);
        float rOuter = state.thickness * pulse * (0.6f + 0.4f * fade);
        float rInner = rOuter * 0.45f;

        int outerR, outerG, outerB, innerR, innerG, innerB;
        if (state.mode == BrimstoneLaserEntity.MODE_SYNERGY) {
            outerR = 195; outerG = 30; outerB = 255;
            innerR = 255; innerG = 230; innerB = 140;
        } else if (state.mode == BrimstoneLaserEntity.MODE_TECH) {
            outerR = 255; outerG = 40; outerB = 60;
            innerR = 255; innerG = 200; innerB = 200;
        } else {
            outerR = 215; outerG = 15; outerB = 25;
            innerR = 255; innerG = 135; innerB = 120;
        }
        int alphaOuter = Math.max(20, (int) (190 * fade));
        int alphaInner = Math.max(30, (int) (245 * fade));

        queue.submitCustom(matrices, RenderLayers.entityTranslucent(BEAM_TEX), (entry, vc) -> {
            drawCrossBeam(entry, vc, dir, side1.multiply(rOuter), side2.multiply(rOuter), outerR, outerG, outerB, alphaOuter);
            drawCrossBeam(entry, vc, dir, side1.multiply(rInner), side2.multiply(rInner), innerR, innerG, innerB, alphaInner);
        });
    }

    private void drawCrossBeam(MatrixStack.Entry entry, VertexConsumer vc, Vec3d end,
                               Vec3d s1, Vec3d s2, int r, int g, int b, int a) {
        drawQuad(entry, vc, s1.multiply(-1), s1, end.add(s1), end.subtract(s1), r, g, b, a);
        drawQuad(entry, vc, s1, s1.multiply(-1), end.subtract(s1), end.add(s1), r, g, b, a);
        drawQuad(entry, vc, s2.multiply(-1), s2, end.add(s2), end.subtract(s2), r, g, b, a);
        drawQuad(entry, vc, s2, s2.multiply(-1), end.subtract(s2), end.add(s2), r, g, b, a);
    }

    private void drawQuad(MatrixStack.Entry entry, VertexConsumer vc,
                          Vec3d p1, Vec3d p2, Vec3d p3, Vec3d p4, int r, int g, int b, int a) {
        int light = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        int overlay = OverlayTexture.DEFAULT_UV;
        vc.vertex(entry, (float) p1.x, (float) p1.y, (float) p1.z).color(r, g, b, a).texture(0, 0).overlay(overlay).light(light).normal(entry, 0, 1, 0);
        vc.vertex(entry, (float) p2.x, (float) p2.y, (float) p2.z).color(r, g, b, a).texture(1, 0).overlay(overlay).light(light).normal(entry, 0, 1, 0);
        vc.vertex(entry, (float) p3.x, (float) p3.y, (float) p3.z).color(r, g, b, a).texture(1, 1).overlay(overlay).light(light).normal(entry, 0, 1, 0);
        vc.vertex(entry, (float) p4.x, (float) p4.y, (float) p4.z).color(r, g, b, a).texture(0, 1).overlay(overlay).light(light).normal(entry, 0, 1, 0);
    }
}
