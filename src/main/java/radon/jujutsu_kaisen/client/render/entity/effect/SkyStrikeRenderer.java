package radon.jujutsu_kaisen.client.render.entity.effect;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.rendertype.RenderType;
import radon.jujutsu_kaisen.client.render.entity.EffectRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.entity.effect.SkyStrikeEntity;

public class SkyStrikeRenderer extends EffectRenderer<SkyStrikeEntity> {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/sky_strike.png");

    private static final float TEXTURE_WIDTH = 208.0F;
    private static final float TEXTURE_HEIGHT = 32.0F;
    private static final float BEAM_MIN_U = 176.0F / TEXTURE_WIDTH;
    private static final float BEAM_MAX_U = 1.0F;
    private static final float PIXEL_SCALE = 1.0F / 16;
    private static final int MAX_HEIGHT = 256;
    private static final float DRAW_FADE_IN_RATE = 2.0F;
    private static final float DRAW_FADE_IN_POINT = 1.0F / DRAW_FADE_IN_RATE;
    private static final float DRAW_OPACITY_MULTIPLIER = 0.7F;
    private static final float RING_RADIUS = 1.6F;
    private static final int RING_FRAME_SIZE = 16;
    private static final int RING_FRAME_COUNT = 6;
    private static final int BEAM_FRAME_COUNT = 31;
    private static final float BEAM_DRAW_START_RADIUS = 2.0F;
    private static final float BEAM_DRAW_END_RADIUS = 0.25F;
    private static final float BEAM_STRIKE_RADIUS = 1.0F;

    public SkyStrikeRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
    }

    private static void vertex(Matrix4f matrix4f, PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float z, float u, float v, float alpha, int packedLight) {
        consumer.addVertex(matrix4f, x, y, z)
                .setColor(1.0F, 1.0F, 1.0F, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    @Override
    protected Effect extractEffect(SkyStrikeEntity pEntity, State state, float pPartialTick) {
        float maxY = (float) (MAX_HEIGHT - pEntity.getY());
        if (maxY < 0 || !pEntity.isStriking(pPartialTick)) return null;

        float drawTime = pEntity.getStrikeDrawTime(pPartialTick);
        float strikeTime = pEntity.getStrikeDamageTime(pPartialTick);
        boolean drawing = pEntity.isStrikeDrawing(pPartialTick);
        float fade = drawing && drawTime < DRAW_FADE_IN_POINT ? drawTime * DRAW_FADE_IN_RATE : 1.0F;
        float opacity = drawing ? fade * DRAW_OPACITY_MULTIPLIER : fade;
        int light = state.lightCoords;

        return (poses, collector, camera) -> {
            float yaw = camera.yRot;
            collector.submitCustomGeometry(poses, RenderTypes.entityTranslucent(TEXTURE), (pose, vertices) -> {
                PoseStack strike = new PoseStack();
                strike.last().set(pose);
                this.drawRing(drawing, drawTime, strikeTime, opacity, strike, vertices, light);
                strike.rotate(Axis.YP.rotationDegrees(-yaw));
                this.drawBeam(drawing, drawTime, strikeTime, opacity, maxY, strike, vertices, light);
            });
        };
    }



    private void drawRing(boolean drawing, float drawTime, float strikeTime, float opacity, PoseStack poseStack, VertexConsumer consumer, int packedLight) {
        int frame = (int) (((drawing ? drawTime : strikeTime) * (RING_FRAME_COUNT + 1.0F)));

        if (frame > RING_FRAME_COUNT) {
            frame = RING_FRAME_COUNT;
        }
        float minU = frame * RING_FRAME_SIZE / TEXTURE_WIDTH;
        float maxU = minU + RING_FRAME_SIZE / TEXTURE_WIDTH;
        float minV = drawing ? 0.0F : RING_FRAME_SIZE / TEXTURE_HEIGHT;
        float maxV = minV + RING_FRAME_SIZE / TEXTURE_HEIGHT;
        float offset = PIXEL_SCALE * RING_RADIUS * (frame % 2);

        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        vertex(matrix4f, pose, consumer, -RING_RADIUS + offset, 0.0F, -RING_RADIUS + offset, minU, minV, opacity, packedLight);
        vertex(matrix4f, pose, consumer, -RING_RADIUS + offset, 0.0F, RING_RADIUS + offset, minU, maxV, opacity, packedLight);
        vertex(matrix4f, pose, consumer, RING_RADIUS + offset, 0.0F, RING_RADIUS + offset, maxU, maxV, opacity, packedLight);
        vertex(matrix4f, pose, consumer, RING_RADIUS + offset, 0.0F, -RING_RADIUS + offset, maxU, minV, opacity, packedLight);
    }

    private void drawBeam(boolean drawing, float drawTime, float strikeTime, float opacity, float maxY, PoseStack poseStack, VertexConsumer builder, int packedLight) {
        int frame = drawing ? 0 : (int) (strikeTime * (BEAM_FRAME_COUNT + 1.0F));

        if (frame > BEAM_FRAME_COUNT) {
            frame = BEAM_FRAME_COUNT;
        }

        float radius = BEAM_STRIKE_RADIUS;

        if (drawing) {
            radius = (BEAM_DRAW_END_RADIUS - BEAM_DRAW_START_RADIUS) * drawTime + BEAM_DRAW_START_RADIUS;
        }
        float minV = frame / TEXTURE_HEIGHT;
        float maxV = (frame + 1.0F) / TEXTURE_HEIGHT;

        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        vertex(matrix4f, pose, builder, -radius, 0.0F, 0.0F, BEAM_MIN_U, minV, opacity, packedLight);
        vertex(matrix4f, pose, builder, -radius, maxY, 0.0F, BEAM_MIN_U, maxV, opacity, packedLight);
        vertex(matrix4f, pose, builder, radius, maxY, 0.0F, BEAM_MAX_U, maxV, opacity, packedLight);
        vertex(matrix4f, pose, builder, radius, 0.0F, 0.0F, BEAM_MAX_U, minV, opacity, packedLight);
    }
}