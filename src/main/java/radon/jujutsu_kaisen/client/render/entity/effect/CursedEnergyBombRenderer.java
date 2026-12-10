package radon.jujutsu_kaisen.client.render.entity.effect;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import radon.jujutsu_kaisen.client.render.entity.EffectRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.JJKRenderTypes;
import radon.jujutsu_kaisen.client.particle.ParticleColors;
import radon.jujutsu_kaisen.entity.effect.CursedEnergyBombEntity;

public class CursedEnergyBombRenderer extends EffectRenderer<CursedEnergyBombEntity> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/cursed_energy_bomb.png");
    private static final int TEXTURE_WIDTH = 128;
    private static final int TEXTURE_HEIGHT = 32;
    private static final float START_RADIUS = 1.3F;

    public CursedEnergyBombRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
    }

    private static void vertex(Matrix4f matrix4f, PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float z, Vector3f color, float u, float v, float alpha, int packedLight) {
        consumer.addVertex(matrix4f, x, y, z)
                .setColor(color.x, color.y, color.z, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    @Override
    protected Effect extractEffect(CursedEnergyBombEntity pEntity, State state, float pPartialTick) {
        if (!(pEntity.getOwner() instanceof LivingEntity owner)) return null;

        Vector3f color = ParticleColors.getCursedEnergyColor(owner);

        boolean clearerView = owner instanceof Player && Minecraft.getInstance().player == owner &&
                Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON;

        double collidePosX = Mth.lerp(pPartialTick, pEntity.prevCollidePosX, pEntity.collidePosX);
        double collidePosY = Mth.lerp(pPartialTick, pEntity.prevCollidePosY, pEntity.collidePosY);
        double collidePosZ = Mth.lerp(pPartialTick, pEntity.prevCollidePosZ, pEntity.collidePosZ);
        double posX = Mth.lerp(pPartialTick, pEntity.xo, pEntity.getX());
        double posY = Mth.lerp(pPartialTick, pEntity.yo, pEntity.getY());
        double posZ = Mth.lerp(pPartialTick, pEntity.zo, pEntity.getZ());
        float yaw = Mth.lerp(pPartialTick, pEntity.yRotO, pEntity.getYRot());
        float pitch = Mth.lerp(pPartialTick, pEntity.xRotO, pEntity.getXRot());

        float length = (float) Math.sqrt(Math.pow(collidePosX - posX, 2) + Math.pow(collidePosY - posY, 2) + Math.pow(collidePosZ - posZ, 2));
        int frame = Mth.floor((pEntity.animation - 1 + pPartialTick) * 2);

        if (frame < 0) {
            frame = pEntity.getFrames() * 2;
        }
        float scale = pEntity.getScale();
        float height = pEntity.getBbHeight();
        int selectedFrame = frame;
        int light = state.lightCoords;
        Vec3 impact = new Vec3(collidePosX - posX, collidePosY - posY, collidePosZ - posZ);
        Direction side = pEntity.side;
        boolean fired = pEntity.getTime() > pEntity.getCharge();

        return (poses, collector, camera) -> {
            poses.pushPose();
            poses.scale(scale, scale, scale);
            poses.translate(0.0F, height / 2, 0.0F);
            Quaternionf orientation = new Quaternionf(camera.orientation);
            float cameraPitch = camera.xRot;
            collector.submitCustomGeometry(poses, JJKRenderTypes.glow(TEXTURE), (pose, consumer) -> {
                PoseStack beam = new PoseStack();
                beam.last().set(pose);
                this.renderStart(selectedFrame, beam, consumer, color, light, clearerView, orientation);
                if (fired) {
                    this.renderBeam(length, yaw, pitch, selectedFrame, beam, consumer, color, light, clearerView, cameraPitch);
                    beam.translate(impact.x, impact.y, impact.z);
                    this.renderEnd(selectedFrame, side, beam, consumer, color, light, orientation);
                }
            });
            poses.popPose();
        };
    }

    private void renderFlatQuad(int frame, PoseStack poseStack, VertexConsumer consumer, Vector3f color, int packedLight) {
        float minU = 16.0F / TEXTURE_WIDTH * frame;
        float minV = 0.0F;
        float maxU = minU + 16.0F / TEXTURE_WIDTH;
        float maxV = minV + 16.0F / TEXTURE_HEIGHT;
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        vertex(matrix4f, pose, consumer, -START_RADIUS, -START_RADIUS, 0.0F, color, minU, minV, 1.0F, packedLight);
        vertex(matrix4f, pose, consumer, -START_RADIUS, START_RADIUS, 0.0F, color, minU, maxV, 1.0F, packedLight);
        vertex(matrix4f, pose, consumer, START_RADIUS, START_RADIUS, 0.0F, color, maxU, maxV, 1.0F, packedLight);
        vertex(matrix4f, pose, consumer, START_RADIUS, -START_RADIUS, 0.0F, color, maxU, minV, 1.0F, packedLight);
    }

    private void renderStart(int frame, PoseStack poseStack, VertexConsumer consumer, Vector3f color, int packedLight, boolean clearerView, Quaternionf orientation) {
        if (clearerView) {
            return;
        }
        poseStack.pushPose();
        poseStack.rotate(orientation);
        this.renderFlatQuad(frame, poseStack, consumer, color, packedLight);
        poseStack.popPose();
    }

    private void renderEnd(int frame, Direction side, PoseStack poseStack, VertexConsumer consumer, Vector3f color, int packedLight, Quaternionf orientation) {
        poseStack.pushPose();
        poseStack.rotate(orientation);
        this.renderFlatQuad(frame, poseStack, consumer, color, packedLight);
        poseStack.popPose();

        if (side == null) {
            return;
        }
        poseStack.pushPose();
        poseStack.rotate(side.getRotation().mul(Axis.XP.rotationDegrees(90.0F)));
        poseStack.translate(0.0F, 0.0F, -0.01F);
        this.renderFlatQuad(frame, poseStack, consumer, color, packedLight);
        poseStack.popPose();
    }

    private void drawBeam(float length, int frame, PoseStack poseStack, VertexConsumer consumer, Vector3f color, int packedLight, boolean clearerView) {
        float minU = 0.0F;
        float minV = 16.0F / TEXTURE_HEIGHT + 1.0F / TEXTURE_HEIGHT * frame;
        float maxU = minU + 20.0F / TEXTURE_WIDTH;
        float maxV = minV + 1.0F / TEXTURE_HEIGHT;
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        float offset = clearerView ? -1.0F : 0.0F;
        vertex(matrix4f, pose, consumer, -1.0F, offset, 0.0F, color, minU, minV, 1.0F, packedLight);
        vertex(matrix4f, pose, consumer, -1.0F, length, 0.0F, color, minU, maxV, 1.0F, packedLight);
        vertex(matrix4f, pose, consumer, 1.0F, length, 0.0F, color, maxU, maxV, 1.0F, packedLight);
        vertex(matrix4f, pose, consumer, 1.0F, offset, 0.0F, color, maxU, minV, 1.0F, packedLight);
    }

    private void renderBeam(float length, float yaw, float pitch, int frame, PoseStack poseStack, VertexConsumer consumer, Vector3f color, int packedLight, boolean clearerView, float cameraPitch) {
        poseStack.pushPose();
        poseStack.rotate(Axis.XP.rotationDegrees(90.0F));
        poseStack.rotate(Axis.ZP.rotationDegrees(yaw - 90.0F));
        poseStack.rotate(Axis.XN.rotationDegrees(pitch));

        poseStack.pushPose();
        poseStack.rotate(Axis.YP.rotationDegrees(cameraPitch + 90.0F));
        this.drawBeam(length, frame, poseStack, consumer, color, packedLight, clearerView);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.rotate(Axis.YN.rotationDegrees(cameraPitch - 90.0F));
        this.drawBeam(length, frame, poseStack, consumer, color, packedLight, clearerView);
        poseStack.popPose();

        poseStack.popPose();
    }
}
