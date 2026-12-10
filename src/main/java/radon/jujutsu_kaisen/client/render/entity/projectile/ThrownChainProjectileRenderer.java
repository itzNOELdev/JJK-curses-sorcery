package radon.jujutsu_kaisen.client.render.entity.projectile;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import radon.jujutsu_kaisen.client.render.entity.EffectRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.visual.visual.BlueFistsVisual;
import radon.jujutsu_kaisen.entity.projectile.ThrownChainProjectile;
import radon.jujutsu_kaisen.util.EntityUtil;
import radon.jujutsu_kaisen.util.RotationUtil;

public class ThrownChainProjectileRenderer extends EffectRenderer<ThrownChainProjectile> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/chain_link.png");

    private static final float SCALE = 0.75F;

    private final ItemModelResolver itemRenderer;

    public ThrownChainProjectileRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);

        this.itemRenderer = pContext.getItemModelResolver();
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix4f, PoseStack.Pose pose, float x, float y, float z, int r, int g, int b, float u, float v, int packedLight) {
        consumer.addVertex(matrix4f, x, y, z)
                .setColor(r, g, b, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    @Override
    protected Effect extractEffect(ThrownChainProjectile pEntity, State state, float pPartialTick) {
        if (!(pEntity.getOwner() instanceof LivingEntity owner)) return null;

        Vec3 ownerPos = BlueFistsVisual.getArmPos(owner, HumanoidArm.RIGHT)
                // This is to position the chain on the model
                .add(RotationUtil.calculateViewVector(0.0F, owner.yBodyRot).scale(0.28125D))
                // This is to center the chain texture thingy
                .add(RotationUtil.calculateViewVector(0.0F, owner.yBodyRot - 90.0F).scale(0.0625D / 2.0F));

        Vec3 relative = pEntity.calculateOffset(pEntity.getTime() + pPartialTick);
        Vec3 offset = relative
                .xRot(90.0F * (Mth.PI / 180.0F))
                .yRot(-(float) Mth.lerp(pPartialTick, owner.yBodyRotO, owner.yBodyRot) * (Mth.PI / 180.0F));




        float yaw;
        float pitch;

        if (pEntity.isReleased()) {
            yaw = Mth.lerp(pPartialTick, pEntity.yRotO, pEntity.getYRot());
            pitch = Mth.lerp(pPartialTick, pEntity.xRotO, pEntity.getXRot());
        } else {
            yaw = 270.0F - Mth.lerp(pPartialTick, owner.yBodyRotO, owner.yBodyRot);
            pitch = 360.0F - ((float) Math.atan2(relative.z, relative.x) * (180.0F / Mth.PI));
        }

        Vec3 projectilePos = pEntity.isReleased() ? EntityUtil.getPosition(pEntity, pEntity.getBbHeight() / 2, pPartialTick) : ownerPos.add(offset);

        Vec3 direction = ownerPos.subtract(projectilePos);
        float f0 = (float) direction.length();
        direction = direction.normalize();

        Quaternionf rotation = new Quaternionf().rotateTo(new Vector3f(0, 1, 0), direction.toVector3f());
        boolean released = pEntity.isReleased();
        float height = pEntity.getBbHeight();
        Vec3 displacement = ownerPos.subtract(0.0, height / 2, 0.0)
                .subtract(EntityUtil.getPosition(pEntity, pPartialTick));
        ItemStackRenderState item = new ItemStackRenderState();
        this.itemRenderer.updateForNonLiving(item, pEntity.getStack(), ItemDisplayContext.GUI, pEntity);
        int light = state.lightCoords;
        int outline = state.outlineColor;

        return (poses, collector, camera) -> {
            poses.pushPose();
            if (!released) {
                poses.translate(displacement.x, displacement.y, displacement.z);
            }

            poses.pushPose();
            if (!released) {
                poses.translate(-offset.x, -offset.y, -offset.z);
            }
            poses.translate(0.0F, height / 2 * (1.0F / SCALE), 0.0F);
            poses.scale(SCALE, SCALE, SCALE);
            poses.rotate(Axis.YP.rotationDegrees(yaw + 90.0F));
            poses.rotate(Axis.ZP.rotationDegrees(135.0F - pitch));
            item.submit(poses, collector, light, OverlayTexture.NO_OVERLAY, outline);
            poses.popPose();

            poses.translate(0.0, height / 2 * (1.0F / SCALE), 0.0);
            poses.rotate(rotation);
            collector.submitCustomGeometry(poses, RenderTypes.entityCutout(TEXTURE),
                    (pose, consumer) -> drawChain(pose, consumer, f0, light));
            poses.popPose();
        };
    }

    private static void drawChain(PoseStack.Pose pose, VertexConsumer consumer, float f0, int pPackedLight) {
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
        vertex(consumer, matrix4f, pose, f4, f0, f5, j, k, l, 0.4999F, f13, pPackedLight);
        vertex(consumer, matrix4f, pose, f4, 0.0F, f5, j, k, l, 0.4999F, f12, pPackedLight);
        vertex(consumer, matrix4f, pose, f6, 0.0F, f7, j, k, l, 0.0F, f12, pPackedLight);
        vertex(consumer, matrix4f, pose, f6, f0, f7, j, k, l, 0.0F, f13, pPackedLight);

        vertex(consumer, matrix4f, pose, f8, f0, f9, j, k, l, 0.4999F, f15, pPackedLight);
        vertex(consumer, matrix4f, pose, f8, 0.0F, f9, j, k, l, 0.4999F, f14, pPackedLight);
        vertex(consumer, matrix4f, pose, f10, 0.0F, f11, j, k, l, 0.0F, f14, pPackedLight);
        vertex(consumer, matrix4f, pose, f10, f0, f11, j, k, l, 0.0F, f15, pPackedLight);
    }
}
