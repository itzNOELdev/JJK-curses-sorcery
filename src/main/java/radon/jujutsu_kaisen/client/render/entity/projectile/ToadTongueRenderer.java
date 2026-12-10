package radon.jujutsu_kaisen.client.render.entity.projectile;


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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.entity.projectile.ToadTongueProjectile;
import radon.jujutsu_kaisen.util.EntityUtil;

public class ToadTongueRenderer extends EffectRenderer<ToadTongueProjectile> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/toad_tongue.png");

    public ToadTongueRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
    }

    private static void vertex(Matrix4f matrix4f, PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float z, int r, int g, int b, float u, float v, int packedLight) {
        consumer.addVertex(matrix4f, x, y, z)
                .setColor(r, g, b, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    @Override
    protected Effect extractEffect(ToadTongueProjectile pEntity, State state, float pPartialTick) {
        if (!(pEntity.getOwner() instanceof LivingEntity owner)) return null;

        Vec3 ownerPos = EntityUtil.getPosition(owner, owner.getEyeHeight() - 0.1D, pPartialTick);
        Vec3 projectilePos = EntityUtil.getPosition(pEntity, pEntity.getBbHeight() / 2, pPartialTick);
        Vec3 relative = ownerPos.subtract(projectilePos);
        float f0 = (float) relative.length();
        relative = relative.normalize();
        float f1 = (float) Math.acos(relative.y);
        float f2 = (float) Math.atan2(relative.z, relative.x);
        float height = pEntity.getBbHeight();
        int pPackedLight = state.lightCoords;
        return (pPoseStack, collector, camera) -> {
            pPoseStack.pushPose();
            pPoseStack.translate(0.0D, height / 2, 0.0D);
            pPoseStack.rotate(Axis.YP.rotationDegrees(((Mth.PI / 2.0F) - f2) * (180.0F / Mth.PI)));
            pPoseStack.rotate(Axis.XP.rotationDegrees(f1 * (180.0F / Mth.PI)));
            collector.submitCustomGeometry(pPoseStack, RenderTypes.entityCutout(TEXTURE),
                    (pose, consumer) -> this.draw(pose, consumer, f0, pPackedLight));
            pPoseStack.popPose();
        };
    }

    private void draw(PoseStack.Pose pose, VertexConsumer consumer, float f0, int pPackedLight) {
        float f3 = -1.0F;
        int j = 255;
        int k = 255;
        int l = 255;
        float f4 = 0.0F;
        float f5 = 0.2F;
        float f6 = 0.0F;
        float f7 = -0.2F;
        float f8 = Mth.cos(f3 + (Mth.PI / 2.0F)) * 0.2F;
        float f9 = Mth.sin(f3 + (Mth.PI / 2.0F)) * 0.2F;
        float f10 = Mth.cos(f3 + (Mth.PI * 1.5F)) * 0.2F;
        float f11 = Mth.sin(f3 + (Mth.PI * 1.5F)) * 0.2F;
        float f12 = 0.0F;
        float f13 = f0 + f12;
        float f14 = 0.75F;
        float f15 = f0 + f14;

        Matrix4f matrix4f = pose.pose();

        vertex(matrix4f, pose, consumer, f4, f0, f5, j, k, l, 0.4999F, f13, pPackedLight);
        vertex(matrix4f, pose, consumer, f4, 0.0F, f5, j, k, l, 0.4999F, f12, pPackedLight);
        vertex(matrix4f, pose, consumer, f6, 0.0F, f7, j, k, l, 0.0F, f12, pPackedLight);
        vertex(matrix4f, pose, consumer, f6, f0, f7, j, k, l, 0.0F, f13, pPackedLight);

        vertex(matrix4f, pose, consumer, f8, f0, f9, j, k, l, 0.4999F, f15, pPackedLight);
        vertex(matrix4f, pose, consumer, f8, 0.0F, f9, j, k, l, 0.4999F, f14, pPackedLight);
        vertex(matrix4f, pose, consumer, f10, 0.0F, f11, j, k, l, 0.0F, f14, pPackedLight);
        vertex(matrix4f, pose, consumer, f10, f0, f11, j, k, l, 0.0F, f15, pPackedLight);
    }


}
