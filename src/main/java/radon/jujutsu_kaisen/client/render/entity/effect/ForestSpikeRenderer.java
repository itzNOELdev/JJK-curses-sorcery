package radon.jujutsu_kaisen.client.render.entity.effect;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import radon.jujutsu_kaisen.client.render.entity.EffectRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.entity.effect.ForestSpikeEntity;

public class ForestSpikeRenderer extends EffectRenderer<ForestSpikeEntity> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/forest_spike.png");
    private static final int TEXTURE_WIDTH = 16;
    private static final int TEXTURE_HEIGHT = 32;
    private static final float WIDTH = (float) TEXTURE_WIDTH / 16;
    private static final float HEIGHT = (float) TEXTURE_HEIGHT / 16;

    public ForestSpikeRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
    }

    @Override
    protected Effect extractEffect(ForestSpikeEntity pEntity, State state, float pPartialTick) {
        float height = pEntity.getBbHeight();
        float yaw = Mth.lerp(pPartialTick, pEntity.yRotO, pEntity.getYRot());
        float pitch = Mth.lerp(pPartialTick, pEntity.xRotO, pEntity.getXRot());
        int pPackedLight = state.lightCoords;
        return (pPoseStack, collector, camera) -> {
            pPoseStack.pushPose();
            pPoseStack.translate(0.0F, height, 0.0F);

            pPoseStack.rotate(Axis.XP.rotationDegrees(180.0F));


            pPoseStack.rotate(Axis.YP.rotationDegrees(yaw));
            pPoseStack.rotate(Axis.XP.rotationDegrees(pitch + 90.0F));

            for (int i = 0; i < 2; i++) {
                pPoseStack.rotate(Axis.YP.rotationDegrees(i * 90.0F));

                RenderType type = RenderTypes.entityCutout(TEXTURE);
                collector.submitCustomGeometry(pPoseStack, type, (pose, consumer) -> {

                float minU = 0.0F;
                float minV = 0.0F;
                float maxU = minU + 16.0F / TEXTURE_WIDTH;
                float maxV = minV + 32.0F / TEXTURE_HEIGHT;
                Matrix4f matrix4f = pose.pose();
                vertex(matrix4f, pose, consumer, -WIDTH, -HEIGHT, 0.0F, minU, minV, pPackedLight);
                vertex(matrix4f, pose, consumer, -WIDTH, HEIGHT, 0.0F, minU, maxV, pPackedLight);
                vertex(matrix4f, pose, consumer, WIDTH, HEIGHT, 0.0F, maxU, maxV, pPackedLight);
                vertex(matrix4f, pose, consumer, WIDTH, -HEIGHT, 0.0F, maxU, minV, pPackedLight);
                });
            }
            pPoseStack.popPose();
        };
    }


    private void vertex(Matrix4f matrix4f, PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float z, float u, float v, int packedLight) {
        consumer.addVertex(matrix4f, x, y, z)
                .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

}
