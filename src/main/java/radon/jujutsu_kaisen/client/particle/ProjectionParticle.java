package radon.jujutsu_kaisen.client.particle;


import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.client.particle.*;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.ability.registry.JJKAbilities;
import radon.jujutsu_kaisen.client.FakeEntityRenderer;
import radon.jujutsu_kaisen.particle.ProjectionParticleOptions;
import radon.jujutsu_kaisen.data.ability.IAbilityData;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;

public class ProjectionParticle extends GeometryParticle {
    private final int entityId;

    private final float yaw;

    @Nullable
    private Entity entity;

    @Nullable
    private FakeEntityRenderer renderer;

    protected ProjectionParticle(ClientLevel pLevel, double pX, double pY, double pZ, ProjectionParticleOptions options) {
        super(pLevel, pX, pY, pZ);

        this.entityId = options.entityId();

        this.yaw = options.yaw();
    }

    @Override
    public void tick() {
        if (this.entity == null) {
            this.entity = this.level.getEntity(this.entityId);

            if (this.entity == null) return;

            this.renderer = new FakeEntityRenderer(this.entity);
            this.renderer.setFullRotation(this.yaw, 0.0F);
        } else {
            IJujutsuCapability cap = this.entity.getCapability(JujutsuCapabilityHandler.INSTANCE);

            if (cap == null) return;

            IAbilityData data = cap.getAbilityData();

            if (!data.isChanneling(JJKAbilities.PROJECTION_SORCERY.get())) {
                this.remove();
            }
        }
    }

    @Override
    protected ParticleGroupRenderState extract(Camera camera, float partialTick) {
        if (this.renderer == null) return null;
        var snapshot = this.renderer.extract(partialTick);
        var position = this.getPos();
        float opacity = 0.25F;
        return (collector, cameraState) -> snapshot.submitFaded(new PoseStack(), collector, cameraState,
                position.x, position.y, position.z, opacity);
    }

    public static class Provider implements ParticleProvider<ProjectionParticleOptions> {
        public Provider(SpriteSet ignored) {
        }

        public Particle createParticle(@NotNull ProjectionParticleOptions pType, @NotNull ClientLevel pLevel, double pX, double pY, double pZ,
                                       double pXSpeed, double pYSpeed, double pZSpeed, RandomSource random) {
            return new ProjectionParticle(pLevel, pX, pY, pZ, pType);
        }
    }
}
