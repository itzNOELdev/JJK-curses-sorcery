package radon.jujutsu_kaisen.client.render.entity.projectile;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import radon.jujutsu_kaisen.client.render.entity.EffectRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.JJKRenderTypes;
import radon.jujutsu_kaisen.entity.projectile.MiniUzumakiProjectile;

public class MiniUzumakiRenderer extends EffectRenderer<MiniUzumakiProjectile> {
    private static final Identifier STILL = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/mini_uzumaki_still.png");
    private static final Identifier BEAM = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/mini_uzumaki_beam.png");
    private static final int TEXTURE_WIDTH = 256;
    private static final int TEXTURE_HEIGHT = 32;
    private static final float START_RADIUS = 1.3F;
    private static final float STILL_SIZE = 0.1F;

    public MiniUzumakiRenderer(EntityRendererProvider.Context pContext) {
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
    protected Effect extractEffect(MiniUzumakiProjectile pEntity, State state, float pPartialTick) {
        if (pEntity.getTime() <= pEntity.getCharge()) return extractCharging(pEntity, pPartialTick);

        boolean clearerView = Minecraft.getInstance().player == pEntity.getOwner() &&
                Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON;

        double collidePosX = pEntity.prevCollidePosX + (pEntity.collidePosX - pEntity.prevCollidePosX) * pPartialTick;
        double collidePosY = pEntity.prevCollidePosY + (pEntity.collidePosY - pEntity.prevCollidePosY) * pPartialTick;
        double collidePosZ = pEntity.prevCollidePosZ + (pEntity.collidePosZ - pEntity.prevCollidePosZ) * pPartialTick;
        double posX = pEntity.xo + (pEntity.getX() - pEntity.xo) * pPartialTick;
        double posY = pEntity.yo + (pEntity.getY() - pEntity.yo) * pPartialTick;
        double posZ = pEntity.zo + (pEntity.getZ() - pEntity.zo) * pPartialTick;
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
            collector.submitCustomGeometry(poses, JJKRenderTypes.glow(BEAM), (pose, consumer) -> {
                PoseStack beam = new PoseStack();
                beam.last().set(pose);
                this.renderStart(selectedFrame, beam, consumer, light, clearerView, orientation);
                if (fired) {
                    this.renderBeam(length, yaw, pitch, selectedFrame, beam, consumer, light, clearerView, cameraPitch);
                    beam.translate(impact.x, impact.y, impact.z);
                    this.renderEnd(selectedFrame, side, beam, consumer, light, orientation);
                }
            });
            poses.popPose();
        };
    }

    private Effect extractCharging(MiniUzumakiProjectile entity, float partialTick) {
        Entity viewer = Minecraft.getInstance().getCameraEntity();
        if (viewer == null) return null;

        float yaw = viewer.getViewYRot(partialTick);
        float pitch = viewer.getViewXRot(partialTick);
        float height = entity.getBbHeight();
        return (poses, collector, camera) -> {
            poses.pushPose();
            poses.translate(0.0, height / 2, 0.0);
            poses.rotate(Axis.YP.rotationDegrees(360.0F - yaw));
            poses.rotate(Axis.XP.rotationDegrees(pitch + 90.0F));
            collector.submitCustomGeometry(poses, RenderTypes.entityCutout(STILL), (pose, consumer) -> {
                Matrix4f matrix4f = pose.pose();
                consumer.addVertex(matrix4f, -STILL_SIZE, 0.0F, -STILL_SIZE)
                        .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                        .setUv(0.0F, 0.0F)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightCoordsUtil.FULL_SKY)
                        .setNormal(0.0F, 1.0F, 0.0F);
                consumer.addVertex(matrix4f, -STILL_SIZE, 0.0F, STILL_SIZE)
                        .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                        .setUv(0.0F, 1.0F)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightCoordsUtil.FULL_SKY)
                        .setNormal(0.0F, 1.0F, 0.0F);
                consumer.addVertex(matrix4f, STILL_SIZE, 0.0F, STILL_SIZE)
                        .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                        .setUv(1.0F, 1.0F)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightCoordsUtil.FULL_SKY)
                        .setNormal(0.0F, 1.0F, 0.0F);
                consumer.addVertex(matrix4f, STILL_SIZE, 0.0F, -STILL_SIZE)
                        .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                        .setUv(1.0F, 0.0F)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightCoordsUtil.FULL_SKY)
                        .setNormal(0.0F, 1.0F, 0.0F);
            });
            poses.popPose();
        };
    }

    private void renderFlatQuad(int frame, PoseStack poseStack, VertexConsumer consumer, int packedLight) {
        float minU = 16.0F / TEXTURE_WIDTH * frame;
        float minV = 0.0F;
        float maxU = minU + 16.0F / TEXTURE_WIDTH;
        float maxV = minV + 16.0F / TEXTURE_HEIGHT;
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        vertex(matrix4f, pose, consumer, -START_RADIUS, -START_RADIUS, 0.0F, minU, minV, 1.0F, packedLight);
        vertex(matrix4f, pose, consumer, -START_RADIUS, START_RADIUS, 0, minU, maxV, 1, packedLight);
        vertex(matrix4f, pose, consumer, START_RADIUS, START_RADIUS, 0, maxU, maxV, 1, packedLight);
        vertex(matrix4f, pose, consumer, START_RADIUS, -START_RADIUS, 0, maxU, minV, 1, packedLight);
    }

    private void renderStart(int frame, PoseStack poseStack, VertexConsumer consumer, int packedLight, boolean clearerView, Quaternionf orientation) {
        if (clearerView) {
            return;
        }
        poseStack.pushPose();
        Quaternionf q = orientation;
        poseStack.rotate(q);
        this.renderFlatQuad(frame, poseStack, consumer, packedLight);
        poseStack.popPose();
    }

    private void renderEnd(int frame, Direction side, PoseStack poseStack, VertexConsumer consumer, int packedLight, Quaternionf orientation) {
        poseStack.pushPose();
        Quaternionf q0 = orientation;
        poseStack.rotate(q0);
        this.renderFlatQuad(frame, poseStack, consumer, packedLight);
        poseStack.popPose();

        if (side == null) {
            return;
        }
        poseStack.pushPose();
        Quaternionf q1 = side.getRotation();
        q1.mul(Axis.XP.rotationDegrees(90.0F));
        poseStack.rotate(q1);
        poseStack.translate(0, 0, -0.01F);
        this.renderFlatQuad(frame, poseStack, consumer, packedLight);
        poseStack.popPose();
    }

    private void drawBeam(float length, int frame, PoseStack poseStack, VertexConsumer consumer, int packedLight, boolean clearerView) {
        float minU = 0.0F;
        float minV = 16.0F / TEXTURE_HEIGHT + 1.0F / TEXTURE_HEIGHT * frame;
        float maxU = minU + 20.0F / TEXTURE_WIDTH;
        float maxV = minV + 1.0F / TEXTURE_HEIGHT;
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        float offset = clearerView ? -1 : 0;
        vertex(matrix4f, pose, consumer, -1.0F, offset, 0.0F, minU, minV, 1.0F, packedLight);
        vertex(matrix4f, pose, consumer, -1.0F, length, 0, minU, maxV, 1, packedLight);
        vertex(matrix4f, pose, consumer, 1.0F, length, 0, maxU, maxV, 1, packedLight);
        vertex(matrix4f, pose, consumer, 1.0F, offset, 0, maxU, minV, 1, packedLight);
    }

    private void renderBeam(float length, float yaw, float pitch, int frame, PoseStack poseStack, VertexConsumer consumer, int packedLight, boolean clearerView, float cameraPitch) {
        poseStack.pushPose();
        poseStack.rotate(Axis.XP.rotationDegrees(90.0F));
        poseStack.rotate(Axis.ZP.rotationDegrees(yaw - 90.0F));
        poseStack.rotate(Axis.XN.rotationDegrees(pitch));

        poseStack.pushPose();
        poseStack.rotate(Axis.YP.rotationDegrees(cameraPitch + 90.0F));
        this.drawBeam(length, frame, poseStack, consumer, packedLight, clearerView);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.rotate(Axis.YN.rotationDegrees(cameraPitch - 90.0F));
        this.drawBeam(length, frame, poseStack, consumer, packedLight, clearerView);
        poseStack.popPose();

        poseStack.popPose();
    }
}
