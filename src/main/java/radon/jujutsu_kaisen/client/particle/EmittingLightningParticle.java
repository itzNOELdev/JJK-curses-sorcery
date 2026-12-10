package radon.jujutsu_kaisen.client.particle;


import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import org.joml.Vector4f;
import radon.jujutsu_kaisen.particle.EmittingLightningParticleOptions;
import radon.jujutsu_kaisen.client.render.entity.effect.BoltEffect;
import radon.jujutsu_kaisen.client.render.entity.effect.BoltRenderer;

public class EmittingLightningParticle extends GeometryParticle {
    private final Vector3f color;
    private final Vec3 direction;
    private final float scale;

    private final BoltRenderer renderer;

    protected EmittingLightningParticle(ClientLevel pLevel, double pX, double pY, double pZ, EmittingLightningParticleOptions options) {
        super(pLevel, pX, pY, pZ);

        this.color = options.color();

        this.direction = options.direction();

        this.scale = Math.max(options.scalar(), (this.random.nextFloat() - 0.5F) * options.scalar());
        this.setSize(this.scale, this.scale);

        this.lifetime = options.lifetime();

        this.renderer = new BoltRenderer();
    }

    @Override
    protected ParticleGroupRenderState extract(Camera camera, float pPartialTicks) {
        PoseStack poseStack = new PoseStack();

        Vec3 offset = this.getPos()
                .add(this.direction.scale(this.random.nextFloat() * this.scale));

        double d0 = Mth.lerp(pPartialTicks, this.xo, this.x);
        double d1 = Mth.lerp(pPartialTicks, this.yo, this.y);
        double d2 = Mth.lerp(pPartialTicks, this.zo, this.z);

        Vec3 cam = camera.position();
        poseStack.translate(d0 - cam.x, d1 - cam.y, d2 - cam.z);

        Vec3 start = new Vec3(this.x, this.y, this.z);
        Vec3 end = new Vec3(offset.x, offset.y, offset.z);
        BoltEffect.BoltRenderInfo info = new BoltEffect.BoltRenderInfo(0.0F, 0.075F, 0.0F, 0.0F,
                new Vector4f(this.color.x, this.color.y, this.color.z, 0.8F), 1.8F);
        BoltEffect bolt = new BoltEffect(info, start, end, (int) (Math.sqrt(start.distanceTo(end) * 100)))
                .size(0.05F)
                .lifespan(this.lifetime - this.age)
                .fade(BoltEffect.FadeFunction.fade(0.5F))
                .spawn(BoltEffect.SpawnFunction.CONSECUTIVE);
        this.renderer.update(null, bolt, pPartialTicks);
        poseStack.translate(-this.x, -this.y, -this.z);
        BoltRenderer.Snapshot snapshot = this.renderer.extract(null, pPartialTicks);
        return (collector, cameraState) -> snapshot.submit(poseStack, collector);
    }

    public static class Provider implements ParticleProvider<EmittingLightningParticleOptions> {
        public Provider(SpriteSet ignored) {
        }

        @Override
        public EmittingLightningParticle createParticle(@NotNull EmittingLightningParticleOptions options, @NotNull ClientLevel level, double x, double y, double z,
                                                        double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            return new EmittingLightningParticle(level, x, y, z, options);
        }
    }
}
