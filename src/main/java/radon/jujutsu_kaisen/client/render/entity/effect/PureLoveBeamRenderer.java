package radon.jujutsu_kaisen.client.render.entity.effect;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import radon.jujutsu_kaisen.client.render.entity.EffectRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.JJKRenderTypes;
import radon.jujutsu_kaisen.entity.effect.PureLoveBeamEntity;

public class PureLoveBeamRenderer extends EffectRenderer<PureLoveBeamEntity> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/pure_love.png");
    private static final int TEXTURE_WIDTH = 16;
    private static final int TEXTURE_HEIGHT = 16;
    private static final float BEAM_RADIUS = 0.25F;

    public PureLoveBeamRenderer(EntityRendererProvider.Context pContext) {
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
    protected Effect extractEffect(PureLoveBeamEntity pEntity, State state, float pPartialTick) {
        double collidePosX = Mth.lerp(pPartialTick, pEntity.prevCollidePosX, pEntity.collidePosX);
        double collidePosY = Mth.lerp(pPartialTick, pEntity.prevCollidePosY, pEntity.collidePosY);
        double collidePosZ = Mth.lerp(pPartialTick, pEntity.prevCollidePosZ, pEntity.collidePosZ);
        double posX = Mth.lerp(pPartialTick, pEntity.xo, pEntity.getX());
        double posY = Mth.lerp(pPartialTick, pEntity.yo, pEntity.getY());
        double posZ = Mth.lerp(pPartialTick, pEntity.zo, pEntity.getZ());
        float yaw = Mth.lerp(pPartialTick, pEntity.prevYaw, pEntity.renderYaw);
        float pitch = Mth.lerp(pPartialTick, pEntity.prevPitch, pEntity.renderPitch);

        // TODO: Fix render yaw and real yaw being out of sync

        float length = (float) Math.sqrt(Math.pow(collidePosX - posX, 2) + Math.pow(collidePosY - posY, 2) + Math.pow(collidePosZ - posZ, 2));
        float height = pEntity.getBbHeight();
        if (pEntity.getTime() <= pEntity.getCharge()) return null;

        float scale = pEntity.getScale();
        int light = state.lightCoords;
        return (poses, collector, camera) -> {
            poses.pushPose();
            poses.translate(0.0F, height / 2, 0.0F);
            collector.submitCustomGeometry(poses, JJKRenderTypes.glow(TEXTURE), (pose, consumer) -> {
                PoseStack beam = new PoseStack();
                beam.last().set(pose);
                this.renderBeam(length, scale, yaw * Mth.RAD_TO_DEG, pitch * Mth.RAD_TO_DEG, beam, consumer, light);
            });
            poses.popPose();
        };
    }

    private void drawBeam(float length, float scale, PoseStack poseStack, VertexConsumer consumer, int packedLight) {
        float minU = 0.0F;
        float minV = 0.0F;
        float maxU = minU + TEXTURE_WIDTH / 16.0F;
        float maxV = minV + TEXTURE_HEIGHT / 16.0F;
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        vertex(matrix4f, pose, consumer, -BEAM_RADIUS * scale, 0.0F, 0.0F, minU, minV, 1.0F, packedLight);
        vertex(matrix4f, pose, consumer, -BEAM_RADIUS * scale, length, 0.0F, minU, maxV, 1.0F, packedLight);
        vertex(matrix4f, pose, consumer, BEAM_RADIUS * scale, length, 0.0F, maxU, maxV, 1.0F, packedLight);
        vertex(matrix4f, pose, consumer, BEAM_RADIUS * scale, 0.0F, 0.0F, maxU, minV, 1.0F, packedLight);
    }

    private void renderBeam(float length, float scale, float yaw, float pitch, PoseStack poseStack, VertexConsumer consumer, int packedLight) {
        poseStack.pushPose();
        poseStack.rotate(Axis.XP.rotationDegrees(90.0F));
        poseStack.rotate(Axis.ZP.rotationDegrees(yaw - 90.0F));
        poseStack.rotate(Axis.XN.rotationDegrees(pitch));

        poseStack.rotate(Axis.YP.rotationDegrees(90.0F));

        this.drawBeam(length, scale, poseStack, consumer, packedLight);

        poseStack.popPose();
    }
}