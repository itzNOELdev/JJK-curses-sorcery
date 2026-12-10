package radon.jujutsu_kaisen.client.particle;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.particle.FireParticleOptions;

public class FireParticle extends GeometryParticle {
    private final float size;
    private float quadSize;

    protected FireParticle(ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, FireParticleOptions options) {
        super(pLevel, pX, pY, pZ);

        this.lifetime = options.lifetime();

        this.xd = pXSpeed;
        this.yd = pYSpeed;
        this.zd = pZSpeed;

        this.size = Math.max(options.scalar(), (this.random.nextFloat() - 0.5F) * options.scalar());

        this.quadSize = this.size * (1.0F - ((float) this.age / this.lifetime));
        this.setSize(this.quadSize, this.quadSize);

        this.hasPhysics = false;
    }

    @Override
    public void tick() {
        super.tick();

        this.quadSize = this.size * (1.0F - ((float) this.age / this.lifetime));
        this.setSize(this.quadSize, this.quadSize);
    }

    private static void fireVertex(PoseStack.Pose pMatrixEntry, VertexConsumer pBuffer, float pX, float pY, float pZ, float pTexU, float pTexV) {
        pBuffer.addVertex(pMatrixEntry.pose(), pX, pY, pZ)
                .setColor(255, 255, 255, 255)
                .setUv(pTexU, pTexV)
                .setUv1(0, 10)
                .setLight(LightCoordsUtil.FULL_BRIGHT)
                .setNormal(pMatrixEntry, 0.0F, 1.0F, 0.0F);
    }

    @Override
    protected ParticleGroupRenderState extract(Camera camera, float partialTick) {
        PoseStack poseStack = new PoseStack();

        double d0 = Mth.lerp(partialTick, this.xo, this.x);
        double d1 = Mth.lerp(partialTick, this.yo, this.y);
        double d2 = Mth.lerp(partialTick, this.zo, this.z);

        Vec3 cam = camera.position();
        poseStack.translate(d0 - cam.x, d1 - cam.y, d2 - cam.z);

        TextureAtlasSprite fire0 = Minecraft.getInstance().getAtlasManager().get(ModelBakery.FIRE_0);
        TextureAtlasSprite fire1 = Minecraft.getInstance().getAtlasManager().get(ModelBakery.FIRE_1);
        float f = this.quadSize * 1.4F;
        poseStack.scale(f, f, f);
        float height = this.quadSize / f;
        poseStack.rotate(Axis.YN.rotationDegrees(camera.yRot()));
        poseStack.rotate(Axis.XP.rotationDegrees(camera.xRot()));
        poseStack.translate(0.0F, 0.0F, -0.3F + (float) ((int) height) * 0.02F);
        return (collector, cameraState) -> collector.submitCustomGeometry(
                poseStack, RenderTypes.entityCutoutCull(TextureAtlas.LOCATION_BLOCKS),
                (pose, vertices) -> drawFlames(pose, vertices, fire0, fire1, height));
    }

    private static void drawFlames(PoseStack.Pose pose, VertexConsumer consumer,
                                   TextureAtlasSprite fire0, TextureAtlasSprite fire1, float height) {
        float f1 = 0.5F;
        float f4 = 0.0F;
        float f5 = 0.0F;
        for (int i = 0; height > 0.0F; ++i) {
            TextureAtlasSprite sprite = i % 2 == 0 ? fire0 : fire1;
            float f6 = sprite.getU0();
            float f7 = sprite.getV0();
            float f8 = sprite.getU1();
            float f9 = sprite.getV1();

            if (i / 2 % 2 == 0) {
                float f10 = f8;
                f8 = f6;
                f6 = f10;
            }

            fireVertex(pose, consumer, f1 - 0.0F, 0.0F - f4, f5, f8, f9);
            fireVertex(pose, consumer, -f1 - 0.0F, 0.0F - f4, f5, f6, f9);
            fireVertex(pose, consumer, -f1 - 0.0F, 1.4F - f4, f5, f6, f7);
            fireVertex(pose, consumer, f1 - 0.0F, 1.4F - f4, f5, f8, f7);

            height -= 0.45F;
            f4 -= 0.45F;
            f1 *= 0.9F;
            f5 += 0.03F;
        }
    }

    public static class Provider implements ParticleProvider<FireParticleOptions> {
        public Provider(SpriteSet ignored) {
        }

        @Override
        public FireParticle createParticle(@NotNull FireParticleOptions options, @NotNull ClientLevel level, double x, double y, double z,
                                           double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            return new FireParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, options);
        }
    }
}
