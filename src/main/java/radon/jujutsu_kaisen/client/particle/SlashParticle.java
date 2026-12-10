package radon.jujutsu_kaisen.client.particle;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.util.HelperMethods;

public class SlashParticle extends GeometryParticle {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/dismantle.png");
    private final int entityId;
    private float roll;
    private float quadSize;
    @Nullable
    private Entity entity;
    @Nullable
    private Vec3 offset;

    protected SlashParticle(ClientLevel pLevel, double pX, double pY, double pZ, int entityId) {
        super(pLevel, pX, pY, pZ);

        this.lifetime = 2;

        this.hasPhysics = false;

        this.entityId = entityId;
    }

    @Override
    public void tick() {
        super.tick();

        this.roll = (this.random.nextFloat() - 0.5F) * 360.0F;

        if (this.entity == null) {
            this.entity = this.level.getEntity(this.entityId);
        } else {
            this.quadSize = 0.1F * (this.random.nextFloat() * 0.5F + 0.5F) * (this.entity.getBbWidth() + this.entity.getBbHeight()) * 20.0F;
            this.setSize(this.quadSize, this.quadSize);

            Vec3 center = this.entity.position().add(0.0D, this.entity.getBbHeight() / 2, 0.0D);
            this.offset = center.add((HelperMethods.RANDOM.nextDouble() - 0.5D) * this.entity.getBbWidth(),
                    (HelperMethods.RANDOM.nextDouble() - 0.5D) * this.entity.getBbHeight(),
                    (HelperMethods.RANDOM.nextDouble() - 0.5D) * this.entity.getBbWidth());

            this.setPos(this.offset.x, this.offset.y, this.offset.z);
        }

        if (this.entity == null || this.entity.isRemoved() || !this.entity.isAlive()) {
            this.remove();
        }
    }

    @Override
    protected @Nullable ParticleGroupRenderState extract(Camera camera, float partialTick) {
        if (this.offset == null) return null;

        PoseStack poseStack = new PoseStack();

        Vec3 cam = camera.position();
        poseStack.translate(this.offset.x - cam.x, this.offset.y - cam.y, this.offset.z - cam.z);

        poseStack.rotate(Axis.YN.rotationDegrees(camera.yRot()));
        poseStack.rotate(Axis.XP.rotationDegrees(camera.xRot() - 90.0F));
        poseStack.rotate(Axis.YP.rotationDegrees(this.roll));

        poseStack.scale(1.0F, 1.0F, 0.2F);

        float halfWidth = this.quadSize / 2.0F;
        return (collector, cameraState) -> collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(TEXTURE),
                (pose, vertices) -> draw(pose.pose(), vertices, halfWidth));
    }

    private static void draw(Matrix4f matrix4f, VertexConsumer consumer, float halfWidth) {
        consumer.addVertex(matrix4f, -halfWidth, 0.0F, -1.0F)
                .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                .setUv(0.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightCoordsUtil.FULL_SKY)
                .setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(matrix4f, -halfWidth, 0.0F, 1.0F)
                .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                .setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightCoordsUtil.FULL_SKY)
                .setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(matrix4f, halfWidth, 0.0F, 1.0F)
                .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                .setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightCoordsUtil.FULL_SKY)
                .setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(matrix4f, halfWidth, 0.0F, -1.0F)
                .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                .setUv(1.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightCoordsUtil.FULL_SKY)
                .setNormal(0.0F, 1.0F, 0.0F);
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        public Provider(SpriteSet ignored) {
        }

        @Override
        public SlashParticle createParticle(@NotNull SimpleParticleType type, @NotNull ClientLevel level, double x, double y, double z,
                                            double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            return new SlashParticle(level, x, y, z, (int) xSpeed);
        }
    }
}
