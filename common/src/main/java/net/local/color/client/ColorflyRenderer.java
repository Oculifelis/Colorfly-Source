package net.local.color.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.local.color.Colorfly;
import net.local.color.entity.AbstractColorflyEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * Draws a colorfly from the original colorfly.geo.json cubes: a two-cube body and the blinking Anim cube,
 * with the glowmask drawn full bright on top, as the original glowing layer did.
 */
public class ColorflyRenderer<T extends AbstractColorflyEntity> extends EntityRenderer<T, ColorflyRenderState> {
    private static final float PX = 1.0F / 16.0F;
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final float NONE = Float.NaN;

    // Each cube: origin xyz, size xyz (model pixels), then six faces (north, east, south, west, up, down) as u, v, du, dv.
    private static final float[][] BODY = {
            {-0.125F, 0.00625F, -0.25F, 0.25F, 0.25F, 0.25F,
                    2, 0, 1, 1, 3, 1, 1, -1, 2, 2, 1, 1, 2, 3, -1, -1, 3, 1, -1, 1, 1, 4, -1, -1},
            {-0.125F, 0.00625F, 0, 0.25F, 0.25F, 0.25F,
                    NONE, 0, 0, 0, 1, 2, 1, -1, 0, 2, 1, 1, 0, 2, 1, -1, 1, 0, -1, 1, 2, 1, -1, -1}};
    private static final float[] ANIM = {-0.12625F, 0.005F, 0, 0.2525F, 0.2525F, 0.2525F,
            3, 0, 1, 1, 0, 3, 1, 1, 1, 2, 1, 1, 2, 2, 1, 1, 3, 2, -1, -1, 3, 1, -1, -1};

    private final Identifier texture;
    private final Identifier glowmask;

    public ColorflyRenderer(EntityRendererProvider.Context ctx, String name) {
        super(ctx);
        this.shadowRadius = 0;
        this.texture = Colorfly.id("textures/entity/" + name + "_texture.png");
        this.glowmask = Colorfly.id("textures/entity/" + name + "_texture_glowmask.png");
    }

    @Override
    public ColorflyRenderState createRenderState() {
        return new ColorflyRenderState();
    }

    @Override
    public void extractRenderState(T entity, ColorflyRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.bodyRot = Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot);
        state.overlay = OverlayTexture.pack(OverlayTexture.u(0), OverlayTexture.v(entity.hurtTime > 0 || entity.deathTime > 0));
        if (entity.clientAnim >= 0) {
            float seconds = (entity.tickCount + partialTick - entity.clientAnimStart) / 20.0F * ColorflyAnimation.SPEED;
            ColorflyAnimation.sample(AbstractColorflyEntity.SIGNALS[entity.clientAnim], seconds, state.animOffset);
        } else {
            state.animOffset[0] = state.animOffset[1] = state.animOffset[2] = 0;
        }
    }

    @Override
    public void submit(ColorflyRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - state.bodyRot));
        int light = state.lightCoords;
        int overlay = state.overlay;
        float[] anim = state.animOffset.clone();
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(this.texture),
                (p, vc) -> drawModel(p, vc, anim, light, overlay));
        collector.submitCustomGeometry(pose, RenderTypes.eyes(this.glowmask),
                (p, vc) -> drawModel(p, vc, anim, FULL_BRIGHT, OverlayTexture.NO_OVERLAY));
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    private static void drawModel(PoseStack.Pose pose, VertexConsumer vc, float[] anim, int light, int overlay) {
        for (float[] cube : BODY) cube(pose, vc, cube, 0, 0, 0, light, overlay);
        cube(pose, vc, ANIM, anim[0], anim[1], anim[2], light, overlay);
    }

    /** One cube in the geo file's space. X is mirrored the way the geo format is read in game. */
    private static void cube(PoseStack.Pose pose, VertexConsumer vc, float[] c, float dx, float dy, float dz, int light, int overlay) {
        float x0 = -(c[0] + c[3] + dx) * PX, x1 = -(c[0] + dx) * PX;
        float y0 = (c[1] + dy) * PX, y1 = (c[1] + c[4] + dy) * PX;
        float z0 = (c[2] + dz) * PX, z1 = (c[2] + c[5] + dz) * PX;
        // Corners listed top-left, bottom-left, bottom-right, top-right as seen from outside the face.
        face(pose, vc, c, 6, light, overlay, 0, 0, -1, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0);   // north
        face(pose, vc, c, 10, light, overlay, -1, 0, 0, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1);  // east
        face(pose, vc, c, 14, light, overlay, 0, 0, 1, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1);   // south
        face(pose, vc, c, 18, light, overlay, 1, 0, 0, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0);   // west
        face(pose, vc, c, 22, light, overlay, 0, 1, 0, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);   // up
        face(pose, vc, c, 26, light, overlay, 0, -1, 0, x1, y0, z0, x1, y0, z1, x0, y0, z1, x0, y0, z0);  // down
    }

    private static void face(PoseStack.Pose pose, VertexConsumer vc, float[] c, int i, int light, int overlay,
                             float nx, float ny, float nz, float... v) {
        if (Float.isNaN(c[i])) return; // the geo file leaves this face out
        float u0 = c[i] / 16.0F, v0 = c[i + 1] / 16.0F;
        float u1 = (c[i] + c[i + 2]) / 16.0F, v1 = (c[i + 1] + c[i + 3]) / 16.0F;
        float[] us = {u0, u0, u1, u1};
        float[] vs = {v0, v1, v1, v0};
        for (int k = 0; k < 4; k++) {
            vc.addVertex(pose, v[k * 3], v[k * 3 + 1], v[k * 3 + 2]).setColor(0xFFFFFFFF).setUv(us[k], vs[k])
                    .setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
        }
    }
}
