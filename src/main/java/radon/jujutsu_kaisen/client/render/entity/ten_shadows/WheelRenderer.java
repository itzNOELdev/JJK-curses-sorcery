package radon.jujutsu_kaisen.client.render.entity.ten_shadows;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.ability.registry.JJKAbilities;
import radon.jujutsu_kaisen.client.visual.ClientVisualHandler;
import radon.jujutsu_kaisen.entity.ten_shadows.WheelEntity;

public class WheelRenderer extends GeoEntityRenderer<WheelEntity, EntityRenderState> {
    private static final DataTicket<Mount> MOUNT = DataTicket.create("jujutsu_kaisen:wheel_mount", Mount.class);

    private record Mount(float yaw, float scale, float height) {
    }

    public WheelRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "wheel")));
    }

    @Override
    public void addRenderData(WheelEntity entity, Void related, EntityRenderState state, float partialTick) {
        super.addRenderData(entity, related, state, partialTick);
        LivingEntity owner = entity.getOwner();
        if (owner == null) return;

        state.addGeckolibData(MOUNT, new Mount(Mth.lerp(partialTick, owner.yBodyRotO, owner.yBodyRot),
                owner.getBbWidth(), entity.getBbHeight()));
    }

    @Override
    public int getRenderColor(WheelEntity entity, Void related, float partialTick) {
        int color = super.getRenderColor(entity, related, partialTick);
        LivingEntity owner = entity.getOwner();
        if (owner == null) return color;

        ClientVisualHandler.ClientData data = ClientVisualHandler.get(owner.getUUID());
        return data != null && data.toggled.contains(JJKAbilities.DOMAIN_AMPLIFICATION.get()) ? color & 0xFF000000 : color;
    }

    @Override
    public void adjustRenderPose(RenderPassInfo<EntityRenderState> pass) {
        Mount mount = pass.renderState().getGeckolibData(MOUNT);
        PoseStack poses = pass.poseStack();
        poses.translate(0.0F, mount.height() / 2, 0.0F);
        poses.rotate(Axis.YP.rotationDegrees(180.0F - mount.yaw()));
        poses.scale(mount.scale(), mount.scale(), mount.scale());
    }

    @Override
    public void submit(EntityRenderState state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.getGeckolibData(MOUNT) != null) {
            super.submit(state, poses, collector, camera);
        }
    }
}
