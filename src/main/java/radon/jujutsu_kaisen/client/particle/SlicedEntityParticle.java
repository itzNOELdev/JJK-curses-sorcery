package radon.jujutsu_kaisen.client.particle;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import radon.jujutsu_kaisen.client.event.TransformationHandler;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import radon.jujutsu_kaisen.client.FakeEntityRenderer;
import radon.jujutsu_kaisen.particle.SlicedEntityParticleOptions;
import radon.jujutsu_kaisen.client.slice.CutModelUtil;
import radon.jujutsu_kaisen.client.slice.GJK;
import radon.jujutsu_kaisen.client.slice.RigidBody;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

// https://github.com/Alcatergit/Hbm-s-Nuclear-Tech-GIT/blob/Custom-1.12.2/src/main/java/com/hbm/render/util/ModelRendererUtil.java
public class SlicedEntityParticle extends GeometryParticle {
    private final int entityId;
    private final Vector3f plane;
    private final float distance;

    @Nullable
    private LivingEntity entity;

    @Nullable
    private FakeEntityRenderer renderer;

    private final List<RigidBody> parts = new ArrayList<>();

    protected SlicedEntityParticle(ClientLevel pLevel, double pX, double pY, double pZ, SlicedEntityParticleOptions options) {
        super(pLevel, pX, pY, pZ);

        this.entityId = options.entityId();
        this.plane = new Vector3f(options.plane());
        this.distance = options.distance();

        this.lifetime = 60 * 20;
    }

    @Override
    protected boolean isVisible(Frustum frustum) {
        return true;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.entity == null) {
            if (this.level.getEntity(this.entityId) instanceof LivingEntity living) {
                this.entity = living;

                this.renderer = new FakeEntityRenderer(this.entity);
            }
        }

        for (RigidBody part : this.parts) part.tick();
    }

    private static void generateChunks(List<List<RigidBody.CutModelData>> chunks, List<RigidBody.CutModelData> toSort) {
        GJK.margin = 0.01F;
        List<RigidBody.CutModelData> chunk = new ArrayList<>();
        boolean removed;

        while (!toSort.isEmpty()) {
            removed = false;

            List<RigidBody.CutModelData> toAdd = new ArrayList<>();

            for (RigidBody.CutModelData a : chunk) {
                Iterator<RigidBody.CutModelData> iter = toSort.iterator();

                while (iter.hasNext()) {
                    RigidBody.CutModelData b = iter.next();

                    if (b.collider.localBox.inflate(0.01F).intersects(a.collider.localBox) &&
                            GJK.collidesAny(null, null, a.collider, b.collider)) {
                        removed = true;
                        toAdd.add(b);
                        iter.remove();
                    }
                }
            }
            chunk.addAll(toAdd);

            if (!removed) {
                if (!chunk.isEmpty()){
                    chunks.add(chunk);
                    chunk = new ArrayList<>();
                }
                chunk.add(toSort.removeFirst());
            }
        }
        if (!chunk.isEmpty()){
            chunks.add(chunk);
        }
        GJK.margin = 0.0F;
    }

    @Override
    protected ParticleGroupRenderState extract(Camera camera, float partialTick) {
        if (this.renderer == null) return null;

        if (this.parts.isEmpty()) {
            var snapshot = this.renderer.extract(partialTick);
            List<RigidBody.CutModelData> top = new ArrayList<>();
            List<RigidBody.CutModelData> bottom = new ArrayList<>();
            CutModelUtil.collect(snapshot, TransformationHandler.cameraState(), this.plane, this.distance, top, bottom);
            List<List<RigidBody.CutModelData>> chunks = new ArrayList<>();
            generateChunks(chunks, top);
            generateChunks(chunks, bottom);

            double x = Mth.lerp(partialTick, this.xo, this.x);
            double y = Mth.lerp(partialTick, this.yo, this.y);
            double z = Mth.lerp(partialTick, this.zo, this.z);
            for (List<RigidBody.CutModelData> chunk : chunks) {
                RigidBody part = new RigidBody(this.level, x, y, z);
                part.addChunk(chunk);
                float direction = chunk.getFirst().flip ? -1.0F : 1.0F;
                part.impulseVelocityDirect(new Vec3(this.plane.x * direction, this.plane.y * direction, this.plane.z * direction),
                        part.globalCentroid);
                this.parts.add(part);
            }
            for (RigidBody part : this.parts) part.addParts(this.parts);
        }
        if (this.parts.isEmpty()) return null;
        int light = Minecraft.getInstance().getEntityRenderDispatcher().getPackedLightCoords(this.entity, partialTick);
        int count = this.parts.size();
        ParticleGroupRenderState[] states = new ParticleGroupRenderState[count];
        for (int i = 0; i < count; i++) {
            states[i] = this.parts.get(i).extract(light, partialTick);
        }
        return (collector, cameraState) -> {
            for (ParticleGroupRenderState state : states) {
                state.submit(collector, cameraState);
            }
        };
    }

    public static class Provider implements ParticleProvider<SlicedEntityParticleOptions> {
        public Provider(SpriteSet ignored) {
        }

        public Particle createParticle(@NotNull SlicedEntityParticleOptions pType, @NotNull ClientLevel pLevel, double pX, double pY, double pZ,
                                       double pXSpeed, double pYSpeed, double pZSpeed, RandomSource random) {
            return new SlicedEntityParticle(pLevel, pX, pY, pZ, pType);
        }
    }
}

