package radon.jujutsu_kaisen.client.render.entity.projectile;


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
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.JJKRenderTypes;
import radon.jujutsu_kaisen.entity.projectile.WorldSlashProjectile;

public class WorldSlashRenderer extends EffectRenderer<WorldSlashProjectile> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/world_slash.png");

    public WorldSlashRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
    }

    @Override
    protected Effect extractEffect(WorldSlashProjectile pEntity, State state, float pPartialTick) {
        float height = pEntity.getBbHeight();
        float yaw = Mth.lerp(pPartialTick, pEntity.yRotO, pEntity.getYRot());
        float pitch = Mth.lerp(pPartialTick, pEntity.xRotO, pEntity.getXRot());

        float factor = (float) pEntity.getLength() / WorldSlashProjectile.MAX_LENGTH;

        RenderType type = JJKRenderTypes.glow(TEXTURE);

        float length = pEntity.getLength() / 2.0F;
        float roll = pEntity.getRoll();
        return (pPoseStack, collector, camera) -> {
            pPoseStack.pushPose();
            pPoseStack.translate(0.0F, height / 2, 0.0F);
            pPoseStack.rotate(Axis.YP.rotationDegrees(yaw));
            pPoseStack.rotate(Axis.XN.rotationDegrees(pitch - 90.0F));
            pPoseStack.rotate(Axis.YP.rotationDegrees(roll));
            pPoseStack.scale(1.0F, 1.0F, 0.2F + (0.2F * factor));
            collector.submitCustomGeometry(pPoseStack, type, (pose, consumer) -> {
                Matrix4f matrix4f = pose.pose();
                consumer.addVertex(matrix4f, -length, 0.0F, -1.0F)
                        .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                        .setUv(0.0F, 0.0F)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightCoordsUtil.FULL_SKY)
                        .setNormal(0.0F, 1.0F, 0.0F);
                consumer.addVertex(matrix4f, -length, 0.0F, 1.0F)
                        .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                        .setUv(0.0F, 1.0F)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightCoordsUtil.FULL_SKY)
                        .setNormal(0.0F, 1.0F, 0.0F);
                consumer.addVertex(matrix4f, length, 0.0F, 1.0F)
                        .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                        .setUv(1.0F, 1.0F)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightCoordsUtil.FULL_SKY)
                        .setNormal(0.0F, 1.0F, 0.0F);
                consumer.addVertex(matrix4f, length, 0.0F, -1.0F)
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
    protected int getBlockLightLevel(@NotNull WorldSlashProjectile pEntity, @NotNull BlockPos pPos) {
        return 15;
    }

}