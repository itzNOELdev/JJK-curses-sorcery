package radon.jujutsu_kaisen.client.render.entity.effect;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import radon.jujutsu_kaisen.client.render.entity.EffectRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import radon.jujutsu_kaisen.client.JJKRenderTypes;
import radon.jujutsu_kaisen.entity.HollowPurpleExplosion;

public class HollowPurpleExplosionRenderer extends EffectRenderer<HollowPurpleExplosion> {
    private static final float HALF_SQRT_3 = (float) (Math.sqrt(3.0D) / 2.0D);

    public HollowPurpleExplosionRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
    }

    private static void vertex01(VertexConsumer pConsumer, Matrix4f pMatrix, int pAlpha) {
        pConsumer.addVertex(pMatrix, 0.0F, 0.0F, 0.0F).setColor(255, 255, 255, pAlpha);
    }

    private static void vertex2(VertexConsumer pConsumer, Matrix4f pMatrix, float p_253704_, float p_253701_) {
        pConsumer.addVertex(pMatrix, -HALF_SQRT_3 * p_253701_, p_253704_, -0.5F * p_253701_).setColor(255, 0, 255, 0);
    }

    private static void vertex3(VertexConsumer pConsumer, Matrix4f pMatrix, float p_253729_, float p_254030_) {
        pConsumer.addVertex(pMatrix, HALF_SQRT_3 * p_254030_, p_253729_, -0.5F * p_254030_).setColor(255, 0, 255, 0);
    }

    private static void vertex4(VertexConsumer pConsumer, Matrix4f pMatrix, float p_253649_, float p_253694_) {
        pConsumer.addVertex(pMatrix, 0.0F, p_253649_, p_253694_).setColor(255, 0, 255, 0);
    }

    @Override
    protected Effect extractEffect(HollowPurpleExplosion pEntity, State state, float pPartialTick) {
        float fraction = (pEntity.getTime() + pPartialTick) / HollowPurpleExplosion.DURATION;
        float height = pEntity.getBbHeight();

        return (poses, collector, camera) -> {
            poses.pushPose();
            poses.translate(0.0F, height / 2, 0.0F);
            collector.submitCustomGeometry(poses, RenderTypes.dragonRays(), (pose, consumer) -> {
                PoseStack rays = new PoseStack();
                rays.last().set(pose);
                draw(rays, consumer, fraction);
            });
            poses.popPose();
        };
    }

    private static void draw(PoseStack pPoseStack, VertexConsumer consumer, float f0) {
        float f1 = Math.min(f0 > 0.8F ? (f0 - 0.8F) / 0.2F : 0.0F, 1.0F);
        RandomSource random = RandomSource.create(432L);
        for (int i = 0; (float) i < (f0 + f0 * f0) / 2.0F * 60.0F; i++) {
            pPoseStack.rotate(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
            pPoseStack.rotate(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
            pPoseStack.rotate(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F));
            pPoseStack.rotate(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
            pPoseStack.rotate(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
            pPoseStack.rotate(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F + f0 * 90.0F));
            float f2 = random.nextFloat() * 20.0F + 5.0F + f1 * 10.0F;
            float f3 = random.nextFloat() * 2.0F + 1.0F + f1 * 2.0F;
            Matrix4f matrix4f = pPoseStack.last().pose();
            int j = (int) (255.0F * (1.0F - f1));
            vertex01(consumer, matrix4f, j);
            vertex2(consumer, matrix4f, f2, f3);
            vertex3(consumer, matrix4f, f2, f3);
            vertex01(consumer, matrix4f, j);
            vertex3(consumer, matrix4f, f2, f3);
            vertex4(consumer, matrix4f, f2, f3);
            vertex01(consumer, matrix4f, j);
            vertex4(consumer, matrix4f, f2, f3);
            vertex2(consumer, matrix4f, f2, f3);
        }
    }

}
