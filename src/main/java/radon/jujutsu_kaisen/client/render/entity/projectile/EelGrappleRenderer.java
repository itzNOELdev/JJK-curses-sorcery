package radon.jujutsu_kaisen.client.render.entity.projectile;


import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.entity.projectile.EelGrappleProjectile;
import radon.jujutsu_kaisen.util.EntityUtil;
import radon.jujutsu_kaisen.util.RotationUtil;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;

public class EelGrappleRenderer extends GeoEntityRenderer<EelGrappleProjectile, EntityRenderState> {

    private static final DataTicket<AttachmentPose> ATTACHMENT = DataTicket.create("jujutsu_kaisen:eelgrapplerenderer_attachment", AttachmentPose.class);

    private record AttachmentPose(float height, float length, float yaw, float pitch) {
    }
    public EelGrappleRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new DefaultedEntityGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "eel_grapple")));
    }

    private static Vec3 getEyePosition(Entity entity, double yOffset, float pPartialTick) {
        Vec3 look = RotationUtil.getTargetAdjustedLookAngle(entity);
        double d0 = entity.xOld + (entity.getX() - entity.xOld) * (double) pPartialTick;
        double d1 = (entity.yOld + (entity.getY() - entity.yOld) * (double) pPartialTick) + entity.getEyeHeight() - yOffset;
        double d2 = entity.zOld + (entity.getZ() - entity.zOld) * (double) pPartialTick;
        return new Vec3(d0, d1, d2).add(look);
    }

    @Override
    public void addRenderData(EelGrappleProjectile animatable, Void related, EntityRenderState state, float partialTick) {
        super.addRenderData(animatable, related, state, partialTick);
        if (!(animatable.getOwner() instanceof LivingEntity owner)) return;

        Vec3 ownerPos = getEyePosition(owner, animatable.getBbHeight(), partialTick);
        Vec3 projectilePos = EntityUtil.getPosition(animatable, animatable.getBbHeight() / 2, partialTick);
        Vec3 relative = ownerPos.subtract(projectilePos);
        float f0 = (float) relative.length();
        relative = relative.normalize();
        float f1 = (float) Math.acos(relative.y);
        float f2 = (float) Math.atan2(relative.z, relative.x);
        state.addGeckolibData(ATTACHMENT, new AttachmentPose(animatable.getBbHeight(), f0, (Mth.HALF_PI - f2) * Mth.RAD_TO_DEG - 180.0F,
                f1 * Mth.RAD_TO_DEG - 90.0F));
    }

    @Override
    public void preRenderPass(RenderPassInfo<EntityRenderState> pass, SubmitNodeCollector collector) {
        super.preRenderPass(pass, collector);
        AttachmentPose attachment = pass.renderState().getGeckolibData(ATTACHMENT);
        if (attachment == null) return;

        PoseStack poses = pass.poseStack();
        poses.translate(0.0F, attachment.height() / 2, 0.0F);
        poses.rotate(Axis.YP.rotationDegrees(attachment.yaw()));
        poses.rotate(Axis.XN.rotationDegrees(attachment.pitch()));
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<EntityRenderState> pass, BoneSnapshots bones) {
        super.adjustModelBonesForRender(pass, bones);
        AttachmentPose attachment = pass.renderState().getGeckolibData(ATTACHMENT);
        if (attachment != null) bones.ifPresent("tail", tail -> tail.setScaleZ(attachment.length()));
    }
}

