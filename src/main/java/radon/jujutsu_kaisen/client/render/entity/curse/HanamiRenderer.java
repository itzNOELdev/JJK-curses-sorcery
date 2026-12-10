package radon.jujutsu_kaisen.client.render.entity.curse;


import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.render.entity.HeadTrackingGeoEntityRenderer;
import radon.jujutsu_kaisen.entity.curse.HanamiEntity;
import com.geckolib.model.DefaultedEntityGeoModel;

public class HanamiRenderer extends HeadTrackingGeoEntityRenderer<HanamiEntity> {
    private static final DataTicket<Boolean> CAST = DataTicket.create("jujutsu_kaisen:hanami_cast", Boolean.class);

    public HanamiRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new DefaultedEntityGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "hanami")));
    }

    @Override
    public void addRenderData(HanamiEntity entity, Void related, EntityRenderState state, float partialTick) {
        super.addRenderData(entity, related, state, partialTick);
        state.addGeckolibData(CAST, entity.hasCast());
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<EntityRenderState> pass, BoneSnapshots bones) {
        super.adjustModelBonesForRender(pass, bones);
        boolean cast = pass.renderState().getOrDefaultGeckolibData(CAST, false);
        bones.ifPresent("wrapping", bone -> bone.skipRender(!cast).skipChildrenRender(!cast));
        bones.ifPresent("left_arm", bone -> bone.skipRender(cast).skipChildrenRender(cast));
    }
}
