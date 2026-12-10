package radon.jujutsu_kaisen.client.render.entity.effect;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import radon.jujutsu_kaisen.client.render.entity.EffectRenderer;
import net.minecraft.util.ARGB;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.JJKRenderTypes;
import radon.jujutsu_kaisen.client.model.entity.effect.FireBeamModel;
import radon.jujutsu_kaisen.client.particle.ParticleColors;
import radon.jujutsu_kaisen.entity.effect.FireBeamEntity;

public class FireBeamRenderer extends EffectRenderer<FireBeamEntity> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/fire_beam.png");
    private static final Identifier CHARGE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/fire_beam_charge.png");
    private static final int TEXTURE_WIDTH = 16;
    private static final int TEXTURE_HEIGHT = 512;
    private static final float BEAM_RADIUS = 0.5F;
    private final FireBeamModel model;

    public FireBeamRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);

        this.model = new FireBeamModel(pContext.bakeLayer(FireBeamModel.LAYER));
    }

    private static void vertex(Matrix4f matrix4f, PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float z, float u, float v, float brightness, int packedLight) {
        consumer.addVertex(matrix4f, x, y, z)
                .setColor(brightness, brightness, brightness, 1.0F)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    @Override
    protected Effect extractEffect(FireBeamEntity entity, State state, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        boolean clearerView = mc.player == entity.getOwner() && mc.options.getCameraType() == CameraType.FIRST_PERSON;
        float yaw = Mth.lerp(partialTick, entity.prevYaw, entity.renderYaw);
        float pitch = Mth.lerp(partialTick, entity.prevPitch, entity.renderPitch);
        float age = entity.getTime() + partialTick;
        int charge = entity.getCharge();
        boolean fired = entity.getTime() >= charge;
        double dx = Mth.lerp(partialTick, entity.prevCollidePosX, entity.collidePosX) - Mth.lerp(partialTick, entity.xo, entity.getX());
        double dy = Mth.lerp(partialTick, entity.prevCollidePosY, entity.collidePosY) - Mth.lerp(partialTick, entity.yo, entity.getY());
        double dz = Mth.lerp(partialTick, entity.prevCollidePosZ, entity.collidePosZ) - Mth.lerp(partialTick, entity.zo, entity.getZ());
        float length = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        int currentFrame = Mth.floor((entity.animation - 1 + partialTick) * 2);
        int frame = currentFrame < 0 ? entity.getFrames() * 2 : currentFrame;
        float brightness = 1.0F - ((float) entity.getTime() / (charge + entity.getDuration() + entity.getFrames()));
        float scale = entity.getScale();
        float height = entity.getBbHeight();
        int light = state.lightCoords;
        Vector3f color = ParticleColors.FIRE_YELLOW;
        int chargeTint = ARGB.colorFromFloat(1.0F, color.x, color.y, color.z);
        FireBeamModel.Animation chargeAnimation = new FireBeamModel.Animation(age, charge);

        return (poses, collector, camera) -> {
            if (!clearerView) {
                poses.pushPose();
                poses.rotate(Axis.YP.rotationDegrees(180.0F - yaw * Mth.RAD_TO_DEG));
                poses.rotate(Axis.ZN.rotationDegrees(pitch));
                collector.submitModel(this.model, chargeAnimation, poses, JJKRenderTypes.glow(CHARGE), light,
                        OverlayTexture.NO_OVERLAY, chargeTint, null, 0);
                poses.popPose();
            }
            if (fired) {
                poses.pushPose();
                poses.scale(scale, scale, scale);
                poses.translate(0.0F, height / 2, 0.0F);
                collector.submitCustomGeometry(poses, JJKRenderTypes.glow(TEXTURE), (pose, vertices) -> {
                    PoseStack beam = new PoseStack();
                    beam.last().set(pose);
                    this.renderBeam(length, yaw * Mth.RAD_TO_DEG, pitch * Mth.RAD_TO_DEG, frame, beam, vertices, brightness, light, clearerView);
                });
                poses.popPose();
            }
        };
    }

    private void drawCube(float length, int frame, PoseStack poseStack, VertexConsumer consumer, float brightness, int packedLight, boolean clearerView) {
        float minU = 0.0F;
        float minV = TEXTURE_HEIGHT / 16.0F * frame;
        float maxU = minU + TEXTURE_WIDTH / 16.0F;
        float maxV = minV + TEXTURE_HEIGHT / 16.0F;
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        float offset = clearerView ? -1.0F : 0.0F;

        vertex(matrix4f, pose, consumer, -BEAM_RADIUS, offset, BEAM_RADIUS, minU, minV, brightness, packedLight);
        vertex(matrix4f, pose, consumer, -BEAM_RADIUS, length, BEAM_RADIUS, minU, maxV, brightness, packedLight);
        vertex(matrix4f, pose, consumer, BEAM_RADIUS, length, BEAM_RADIUS, maxU, maxV, brightness, packedLight);
        vertex(matrix4f, pose, consumer, BEAM_RADIUS, offset, BEAM_RADIUS, maxU, minV, brightness, packedLight);

        vertex(matrix4f, pose, consumer, BEAM_RADIUS, offset, -BEAM_RADIUS, minU, minV, brightness, packedLight);
        vertex(matrix4f, pose, consumer, BEAM_RADIUS, length, -BEAM_RADIUS, minU, maxV, brightness, packedLight);
        vertex(matrix4f, pose, consumer, -BEAM_RADIUS, length, -BEAM_RADIUS, maxU, maxV, brightness, packedLight);
        vertex(matrix4f, pose, consumer, -BEAM_RADIUS, offset, -BEAM_RADIUS, maxU, minV, brightness, packedLight);

        vertex(matrix4f, pose, consumer, -BEAM_RADIUS, length, -BEAM_RADIUS, minU, minV, brightness, packedLight);
        vertex(matrix4f, pose, consumer, -BEAM_RADIUS, length, BEAM_RADIUS, minU, maxV, brightness, packedLight);
        vertex(matrix4f, pose, consumer, BEAM_RADIUS, length, BEAM_RADIUS, maxU, maxV, brightness, packedLight);
        vertex(matrix4f, pose, consumer, BEAM_RADIUS, length, -BEAM_RADIUS, maxU, minV, brightness, packedLight);

        vertex(matrix4f, pose, consumer, -BEAM_RADIUS, offset, -BEAM_RADIUS, minU, minV, brightness, packedLight);
        vertex(matrix4f, pose, consumer, -BEAM_RADIUS, offset, BEAM_RADIUS, minU, maxV, brightness, packedLight);
        vertex(matrix4f, pose, consumer, BEAM_RADIUS, offset, BEAM_RADIUS, maxU, maxV, brightness, packedLight);
        vertex(matrix4f, pose, consumer, BEAM_RADIUS, offset, -BEAM_RADIUS, maxU, minV, brightness, packedLight);

        vertex(matrix4f, pose, consumer, -BEAM_RADIUS, length, -BEAM_RADIUS, minU, minV, brightness, packedLight);
        vertex(matrix4f, pose, consumer, -BEAM_RADIUS, length, BEAM_RADIUS, minU, maxV, brightness, packedLight);
        vertex(matrix4f, pose, consumer, -BEAM_RADIUS, offset, BEAM_RADIUS, maxU, maxV, brightness, packedLight);
        vertex(matrix4f, pose, consumer, -BEAM_RADIUS, offset, -BEAM_RADIUS, maxU, minV, brightness, packedLight);

        vertex(matrix4f, pose, consumer, BEAM_RADIUS, length, -BEAM_RADIUS, minU, minV, brightness, packedLight);
        vertex(matrix4f, pose, consumer, BEAM_RADIUS, length, BEAM_RADIUS, minU, maxV, brightness, packedLight);
        vertex(matrix4f, pose, consumer, BEAM_RADIUS, offset, BEAM_RADIUS, maxU, maxV, brightness, packedLight);
        vertex(matrix4f, pose, consumer, BEAM_RADIUS, offset, -BEAM_RADIUS, maxU, minV, brightness, packedLight);
    }

    private void renderBeam(float length, float yaw, float pitch, int frame, PoseStack poseStack, VertexConsumer consumer, float brightness, int packedLight, boolean clearerView) {
        poseStack.pushPose();
        poseStack.rotate(Axis.XP.rotationDegrees(90.0F));
        poseStack.rotate(Axis.ZP.rotationDegrees(yaw - 90.0F));
        poseStack.rotate(Axis.XN.rotationDegrees(pitch));

        this.drawCube(length, frame, poseStack, consumer, brightness, packedLight, clearerView);

        poseStack.popPose();
    }

    @Override
    protected int getBlockLightLevel(@NotNull FireBeamEntity pEntity, @NotNull BlockPos pPos) {
        return 15;
    }

}
