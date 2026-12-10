package radon.jujutsu_kaisen.client.particle;


import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.client.FakeEntityRenderer;
import radon.jujutsu_kaisen.particle.MirageParticleOptions;

public class MirageParticle extends GeometryParticle {
    private final int entityId;
    private float alpha = 1.0F;

    @Nullable
    private Entity entity;

    @Nullable
    private FakeEntityRenderer renderer;

    protected MirageParticle(ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, MirageParticleOptions options) {
        super(pLevel, pX, pY, pZ);

        this.lifetime = 10;

        this.xd = pXSpeed;
        this.yd = pYSpeed;
        this.zd = pZSpeed;

        this.entityId = options.entityId();
    }

    @Override
    public void tick() {
        super.tick();

        this.alpha = 1.0F - ((float) this.age / this.lifetime);

        if (this.entity == null) {
            this.entity = this.level.getEntity(this.entityId);

            if (this.entity == null) return;

            this.renderer = new FakeEntityRenderer(this.entity);
        }
    }

    @Override
    protected ParticleGroupRenderState extract(Camera camera, float partialTick) {
        if (this.renderer == null) return null;
        var snapshot = this.renderer.extract(partialTick);
        var position = this.getPos();
        float opacity = this.alpha;
        return (collector, cameraState) -> snapshot.submitFaded(new PoseStack(), collector, cameraState,
                position.x, position.y, position.z, opacity);
    }

    public static class Provider implements ParticleProvider<MirageParticleOptions> {
        public Provider(SpriteSet ignored) {
        }

        public Particle createParticle(@NotNull MirageParticleOptions pType, @NotNull ClientLevel pLevel, double pX, double pY, double pZ,
                                       double pXSpeed, double pYSpeed, double pZSpeed, RandomSource random) {
            return new MirageParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, pType);
        }
    }
}
