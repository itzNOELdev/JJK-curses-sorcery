package radon.jujutsu_kaisen.client.render.entity.effect;


import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import org.joml.Vector4f;
import radon.jujutsu_kaisen.client.particle.ParticleColors;
import radon.jujutsu_kaisen.entity.effect.LightningEntity;

public class LightningRenderer extends EntityRenderer<LightningEntity, LightningRenderer.State> {
    private final BoltRenderer renderer;

    public LightningRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);

        this.renderer = new BoltRenderer();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(LightningEntity pEntity, State state, float pPartialTick) {
        super.extractRenderState(pEntity, state, pPartialTick);
        if (!(pEntity.getOwner() instanceof LivingEntity owner)) return;

        Vector3f color = ParticleColors.getCursedEnergyColor(owner);

        Vec3 start = new Vec3(pEntity.getX(), pEntity.getY(), pEntity.getZ());
        Vec3 end = new Vec3(pEntity.collidePosX, pEntity.collidePosY, pEntity.collidePosZ);
        BoltEffect.BoltRenderInfo info = new BoltEffect.BoltRenderInfo(1.0F, 0.1F, 0.1F, 0.1F,
                new Vector4f(color.x, color.y, color.z, 0.8F), 1.4F);
        BoltEffect bolt = new BoltEffect(info, start, end, (int) (Math.sqrt(start.distanceTo(end))) * 10)
                .size(0.05F)
                .lifespan(1)
                .fade(BoltEffect.FadeFunction.NONE)
                .spawn(BoltEffect.SpawnFunction.CONSECUTIVE);
        this.renderer.update(pEntity.getId(), bolt, pPartialTick);
        state.bolt = this.renderer.extract(pEntity.getId(), pPartialTick);
        state.origin = pEntity.position().subtract(0.0, pEntity.getBbHeight() / 2.0, 0.0);
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.bolt == null) return;

        poses.pushPose();
        poses.translate(-state.origin.x, -state.origin.y, -state.origin.z);
        state.bolt.submit(poses, collector);
        poses.popPose();
    }

    public static final class State extends EntityRenderState {
        private BoltRenderer.Snapshot bolt;
        private Vec3 origin;
    }

    @Override
    protected int getBlockLightLevel(@NotNull LightningEntity pEntity, @NotNull BlockPos pPos) {
        return 15;
    }
}
