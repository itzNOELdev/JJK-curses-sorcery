package radon.jujutsu_kaisen.client.render.entity;


import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.entity.domain.ChimeraShadowGardenEntity;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;

public class ChimeraShadowGardenRenderer extends GeoEntityRenderer<ChimeraShadowGardenEntity, EntityRenderState> {

    private static final DataTicket<Transform> TRANSFORM = DataTicket.create("jujutsu_kaisen:chimera_shadow_garden_renderer_transform", Transform.class);

    private record Transform(float yaw) {}
    public ChimeraShadowGardenRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new DefaultedEntityGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "chimera_shadow_garden")));
    }

    @Override
    public void addRenderData(ChimeraShadowGardenEntity animatable, Void related, EntityRenderState state, float partialTick) {
        super.addRenderData(animatable, related, state, partialTick);
        state.addGeckolibData(TRANSFORM, new Transform(Mth.lerp(partialTick, animatable.yRotO, animatable.getYRot())));
    }

    @Override
    public void preRenderPass(RenderPassInfo<EntityRenderState> pass, SubmitNodeCollector collector) {
        super.preRenderPass(pass, collector);
        Transform data = pass.renderState().getGeckolibData(TRANSFORM);
        PoseStack poseStack = pass.poseStack();
        poseStack.rotate(Axis.YP.rotationDegrees(data.yaw()));
    }
}
