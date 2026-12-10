package radon.jujutsu_kaisen.client.particle;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleGroupsEvent;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.JujutsuKaisen;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = JujutsuKaisen.MOD_ID, value = Dist.CLIENT)
public abstract class GeometryParticle extends Particle {
    private static final ParticleRenderType GROUP = new ParticleRenderType("jujutsu_kaisen:geometry", "JJK");

    protected GeometryParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
    }

    @Override
    public final ParticleRenderType getGroup() {
        return GROUP;
    }

    protected boolean isVisible(Frustum frustum) {
        return frustum.isVisible(this.getBoundingBox());
    }

    protected abstract @Nullable ParticleGroupRenderState extract(Camera camera, float partialTick);

    @SubscribeEvent
    public static void registerParticleGroup(RegisterParticleGroupsEvent event) {
        event.register(GROUP, Group::new);
    }

    private static class Group extends ParticleGroup<GeometryParticle> {
        private Group(ParticleEngine engine) {
            super(engine);
        }

        @Override
        public ParticleGroupRenderState extractRenderState(Frustum frustum, Camera camera, float partialTick) {
            List<ParticleGroupRenderState> states = new ArrayList<>();
            for (GeometryParticle particle : this.particles) {
                if (!particle.isVisible(frustum)) continue;

                ParticleGroupRenderState state = particle.extract(camera, partialTick);
                if (state != null) states.add(state);
            }
            return (collector, cameraState) -> states.forEach(state -> state.submit(collector, cameraState));
        }
    }
}
