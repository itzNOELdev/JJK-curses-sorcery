package radon.jujutsu_kaisen.client.render.entity;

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
import radon.jujutsu_kaisen.entity.EmberInsectFlightEntity;

public class EmberInsectFlightRenderer extends GeoEntityRenderer<EmberInsectFlightEntity, EntityRenderState> {
    private static final DataTicket<Formation> FORMATION = DataTicket.create("jujutsu_kaisen:ember_flight", Formation.class);

    private record Formation(float yaw, float separation, float yOffset) {
    }

    public EmberInsectFlightRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "ember_insect")));
    }

    @Override
    public void addRenderData(EmberInsectFlightEntity entity, Void related, EntityRenderState state, float partialTick) {
        super.addRenderData(entity, related, state, partialTick);
        LivingEntity owner = entity.getOwner();
        if (owner == null) return;

        state.addGeckolibData(FORMATION, new Formation(Mth.lerp(partialTick, owner.yBodyRotO, owner.yBodyRot),
                owner.getBbWidth() / 2.0F, entity.getBbHeight() / 2.0F));
    }

    @Override
    public void adjustRenderPose(RenderPassInfo<EntityRenderState> pass) {
        pass.poseStack().translate(0.0F, 0.01F, 0.0F);
    }

    @Override
    public void submit(EntityRenderState state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        Formation formation = state.getGeckolibData(FORMATION);
        if (formation == null) return;

        poses.pushPose();
        poses.rotate(Axis.YP.rotationDegrees(180.0F - formation.yaw()));

        for (int side = -1; side <= 1; side += 2) {
            poses.pushPose();
            poses.translate(side * formation.separation(), formation.yOffset(), 0.0F);
            super.submit(state, poses, collector, camera);
            poses.popPose();
        }
        poses.popPose();
    }
}
