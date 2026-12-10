package radon.jujutsu_kaisen.client.render.entity;


import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import radon.jujutsu_kaisen.entity.JJKPartEntity;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoEntityRenderer;

public class SegmentRenderer<T extends JJKPartEntity<?> & GeoAnimatable> extends GeoEntityRenderer<T, EntityRenderState> {
    private static final DataTicket<Transform> TRANSFORM = DataTicket.create("jujutsu_kaisen:segment_transform", Transform.class);

    private record Transform(float yaw, float pitch) {
    }

    public SegmentRenderer(EntityRendererProvider.Context renderManager, GeoModel<T> model) {
        super(renderManager, model);
    }

    @Override
    public int getPackedOverlay(T animatable, Void related, float u, float partialTick) {
        if (!(animatable.getParent() instanceof LivingEntity entity))
            return OverlayTexture.NO_OVERLAY;

        return OverlayTexture.pack(OverlayTexture.u(u),
                OverlayTexture.v(entity.hurtTime > 0 || entity.deathTime > 0));
    }

    @Override
    public void addRenderData(T animatable, Void related, EntityRenderState state, float partialTick) {
        super.addRenderData(animatable, related, state, partialTick);
        state.addGeckolibData(TRANSFORM, new Transform(Mth.rotLerp(partialTick, animatable.yRotO, animatable.getYRot()), Mth.lerp(partialTick, animatable.xRotO, animatable.getXRot())));
    }

    @Override
    public void preRenderPass(RenderPassInfo<EntityRenderState> pass, SubmitNodeCollector collector) {
        super.preRenderPass(pass, collector);
        Transform data = pass.renderState().getGeckolibData(TRANSFORM);
        PoseStack poseStack = pass.poseStack();
        poseStack.rotate(Axis.YP.rotationDegrees(360.0F - data.yaw()));
        poseStack.rotate(Axis.XP.rotationDegrees(data.pitch()));
    }
}
