package radon.jujutsu_kaisen.client.render.entity.effect;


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
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.entity.effect.FerociousBodyRepelEntity;
import radon.jujutsu_kaisen.util.EntityUtil;
import radon.jujutsu_kaisen.util.RotationUtil;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;

public class FerociousBodyRepelRenderer extends GeoEntityRenderer<FerociousBodyRepelEntity, EntityRenderState> {

    private static final DataTicket<AttachmentPose> ATTACHMENT = DataTicket.create("jujutsu_kaisen:ferociousbodyrepelrenderer_attachment", AttachmentPose.class);

    private record AttachmentPose(float height, float length, float yaw, float pitch) {
    }

    private static final DataTicket<String> TEXTURE_SUFFIX = DataTicket.create("jujutsu_kaisen:ferocious_body_repel_renderer_texture_suffix", String.class);
    public FerociousBodyRepelRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new DefaultedEntityGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "ferocious_body_repel")));
    }

    private static Vec3 getEyePosition(Entity entity, double yOffset, float pPartialTick) {
        Vec3 look = RotationUtil.getTargetAdjustedLookAngle(entity);
        return new Vec3(
                Mth.lerp(pPartialTick, entity.xOld, entity.getX()),
                Mth.lerp(pPartialTick, entity.yOld, entity.getY()) + entity.getEyeHeight() - yOffset,
                Mth.lerp(pPartialTick, entity.zOld, entity.getZ())
        ).add(look);
    }

    @Override
    public void addRenderData(FerociousBodyRepelEntity animatable, Void related, EntityRenderState state, float partialTick) {
        super.addRenderData(animatable, related, state, partialTick);
        state.addGeckolibData(TEXTURE_SUFFIX, "_" + animatable.getVariant());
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

    @Override
    public @NotNull Identifier getTextureLocation(EntityRenderState state) {
        Identifier key = super.getTextureLocation(state);
        String suffix = state.getOrDefaultGeckolibData(TEXTURE_SUFFIX, "");
        return key.withPath(path -> path.replace(".png", suffix + ".png"));
    }
}
