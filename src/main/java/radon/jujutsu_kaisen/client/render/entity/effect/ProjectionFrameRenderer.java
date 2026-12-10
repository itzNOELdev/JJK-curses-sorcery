package radon.jujutsu_kaisen.client.render.entity.effect;

import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import radon.jujutsu_kaisen.client.FakeEntityRenderer;
import radon.jujutsu_kaisen.client.render.entity.EffectRenderer;
import radon.jujutsu_kaisen.entity.effect.ProjectionFrameEntity;

public class ProjectionFrameRenderer extends EffectRenderer<ProjectionFrameEntity> {
    private static final RenderType GLASS = RenderTypes.entityCutout(Identifier.withDefaultNamespace("textures/block/glass.png"));
    private static final float SIZE = 1.0F;

    public ProjectionFrameRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected Effect extractEffect(ProjectionFrameEntity entity, State state, float partialTick) {
        LivingEntity victim = entity.getVictim();
        if (victim == null) return null;
        float yaw = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
        float height = victim.getBbHeight() / 2.0F;
        float scale = Math.max(victim.getBbWidth(), height + 0.3F);
        FakeEntityRenderer renderer = new FakeEntityRenderer(victim);
        renderer.setFullRotation(yaw, 0.0F);
        FakeEntityRenderer.Snapshot snapshot = renderer.extract(partialTick);

        return (poses, collector, camera) -> {
            poses.pushPose();
            poses.rotate(Axis.YP.rotationDegrees(360.0F - yaw));
            poses.pushPose();
            poses.scale(1.0F, 1.0F, 0.02F);
            snapshot.submit(poses, collector, camera);
            poses.popPose();

            poses.translate(0.0D, height, 0.0D);
            poses.scale(scale, scale, 1.0F);
            poses.rotate(Axis.XP.rotationDegrees(90.0F));
            collector.submitCustomGeometry(poses, GLASS, (pose, consumer) -> {
                var matrix4f = pose.pose();
                consumer.addVertex(matrix4f, -SIZE, 0.0F, -SIZE)
                        .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                        .setUv(0.0F, 0.0F)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightCoordsUtil.FULL_SKY)
                        .setNormal(0.0F, 1.0F, 0.0F);
                consumer.addVertex(matrix4f, -SIZE, 0.0F, SIZE)
                        .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                        .setUv(0.0F, 1.0F)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightCoordsUtil.FULL_SKY)
                        .setNormal(0.0F, 1.0F, 0.0F);
                consumer.addVertex(matrix4f, SIZE, 0.0F, SIZE)
                        .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                        .setUv(1.0F, 1.0F)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightCoordsUtil.FULL_SKY)
                        .setNormal(0.0F, 1.0F, 0.0F);
                consumer.addVertex(matrix4f, SIZE, 0.0F, -SIZE)
                        .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                        .setUv(1.0F, 0.0F)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightCoordsUtil.FULL_SKY)
                        .setNormal(0.0F, 1.0F, 0.0F);
            });
            poses.popPose();
        };
    }

    @Override
    protected int getBlockLightLevel(ProjectionFrameEntity entity, BlockPos pos) {
        return 15;
    }
}
