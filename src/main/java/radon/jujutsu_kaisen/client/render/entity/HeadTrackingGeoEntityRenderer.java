package radon.jujutsu_kaisen.client.render.entity;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class HeadTrackingGeoEntityRenderer<T extends LivingEntity & GeoAnimatable> extends GeoEntityRenderer<T, EntityRenderState> {
    protected HeadTrackingGeoEntityRenderer(EntityRendererProvider.Context context, GeoModel<T> model) {
        super(context, model);
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<EntityRenderState> pass, BoneSnapshots bones) {
        super.adjustModelBonesForRender(pass, bones);

        if (pass.renderState() instanceof LivingEntityRenderState state) {
            bones.ifPresent("head", head -> head.setRotY(state.yRot * Mth.DEG_TO_RAD).setRotX(state.xRot * Mth.DEG_TO_RAD));
        }
    }
}
