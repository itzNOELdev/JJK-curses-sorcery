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
import radon.jujutsu_kaisen.entity.projectile.FireArrowProjectile;

public class FireArrowRenderer extends EffectRenderer<FireArrowProjectile> {
    private static final int TEXTURE_WIDTH = 32;
    private static final int STARTUP_TEXTURE_HEIGHT = 256;
    private static final int STILL_TEXTURE_HEIGHT = 128;
    private static final Identifier STARTUP = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/fire_arrow_startup.png");
    private static final Identifier STILL = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/fire_arrow.png");

    public FireArrowRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
    }

    @Override
    protected Effect extractEffect(FireArrowProjectile pEntity, State state, float pPartialTick) {
        float height = pEntity.getBbHeight();
        float yaw = Mth.lerp(pPartialTick, pEntity.yRotO, pEntity.getYRot());
        float pitch = Mth.lerp(pPartialTick, pEntity.xRotO, pEntity.getXRot());

        boolean still = pEntity.getTime() + pPartialTick >= FireArrowProjectile.DELAY;
        RenderType type = JJKRenderTypes.glow(still ? STILL : STARTUP);

        int frame = Mth.floor((pEntity.animation - 1 + pPartialTick) * 2);

        if (frame < 0) {
            frame = (still ? FireArrowProjectile.STILL_FRAMES : FireArrowProjectile.STARTUP_FRAMES) * 2;
        }

        float minU = 0.0F;
        float minV = 32.0F / (still ? STILL_TEXTURE_HEIGHT : STARTUP_TEXTURE_HEIGHT) * frame;
        float maxU = minU + 32.0F / TEXTURE_WIDTH;
        float maxV = minV + 32.0F / (still ? STILL_TEXTURE_HEIGHT : STARTUP_TEXTURE_HEIGHT);
        return (pPoseStack, collector, camera) -> {
            pPoseStack.pushPose();
            pPoseStack.translate(0.0F, height / 2, 0.0F);
            pPoseStack.rotate(Axis.YN.rotationDegrees(yaw + 90.0F));
            pPoseStack.rotate(Axis.ZN.rotationDegrees(pitch));
            pPoseStack.rotate(Axis.XP.rotationDegrees(90.0F));
            pPoseStack.scale(1.5F, 1.5F, 1.5F);
            collector.submitCustomGeometry(pPoseStack, type, (pose, consumer) -> {
                Matrix4f matrix4f = pose.pose();
                consumer.addVertex(matrix4f, -1.0F, 0.0F, -1.0F)
                        .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                        .setUv(minU, minV)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightCoordsUtil.FULL_SKY)
                        .setNormal(0.0F, 1.0F, 0.0F);
                consumer.addVertex(matrix4f, -1.0F, 0.0F, 1.0F)
                        .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                        .setUv(minU, maxV)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightCoordsUtil.FULL_SKY)
                        .setNormal(0.0F, 1.0F, 0.0F);
                consumer.addVertex(matrix4f, 1.0F, 0.0F, 1.0F)
                        .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                        .setUv(maxU, maxV)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightCoordsUtil.FULL_SKY)
                        .setNormal(0.0F, 1.0F, 0.0F);
                consumer.addVertex(matrix4f, 1.0F, 0.0F, -1.0F)
                        .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                        .setUv(maxU, minV)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightCoordsUtil.FULL_SKY)
                        .setNormal(0.0F, 1.0F, 0.0F);
            });
            pPoseStack.popPose();
        };
    }


    @Override
    protected int getBlockLightLevel(@NotNull FireArrowProjectile pEntity, @NotNull BlockPos pPos) {
        return 15;
    }

}
