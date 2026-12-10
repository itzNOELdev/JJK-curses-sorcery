package radon.jujutsu_kaisen.client.render.entity.effect;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.rendertype.RenderType;
import radon.jujutsu_kaisen.client.render.entity.EffectRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import radon.jujutsu_kaisen.client.JJKRenderTypes;
import radon.jujutsu_kaisen.entity.effect.AirFrameEntity;

public class AirFrameRenderer extends EffectRenderer<AirFrameEntity> {
    private static final Identifier TEXTURE = Identifier.parse("textures/block/glass.png");
    private static final RenderType RENDER_TYPE = net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(TEXTURE);
    private static final float SIZE = 1.0F;

    public AirFrameRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
    }

    @Override
    protected Effect extractEffect(AirFrameEntity pEntity, State state, float pPartialTick) {
        float height = pEntity.getBbHeight();
        float yaw = Mth.lerp(pPartialTick, pEntity.yRotO, pEntity.getYRot());
        float pitch = Mth.lerp(pPartialTick, pEntity.xRotO, pEntity.getXRot());
        return (pPoseStack, collector, camera) -> {
            pPoseStack.pushPose();
            pPoseStack.translate(0.0F, height / 2, 0.0F);
            pPoseStack.rotate(Axis.YP.rotationDegrees(360.0F - yaw));
            pPoseStack.rotate(Axis.XP.rotationDegrees(pitch - 90.0F));
            collector.submitCustomGeometry(pPoseStack, RENDER_TYPE, (pose, consumer) -> {
                Matrix4f matrix4f = pose.pose();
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
            pPoseStack.popPose();
        };
    }



    @Override
    protected int getBlockLightLevel(@NotNull AirFrameEntity pEntity, @NotNull BlockPos pPos) {
        return 15;
    }
}