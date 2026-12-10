package radon.jujutsu_kaisen.client.render.entity.curse;


import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.render.entity.HeadTrackingGeoEntityRenderer;
import radon.jujutsu_kaisen.entity.curse.KoGuyEntity;
import com.geckolib.model.DefaultedEntityGeoModel;

public class KoGuyRenderer extends HeadTrackingGeoEntityRenderer<KoGuyEntity> {
    public KoGuyRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new DefaultedEntityGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "ko_guy")));
    }
}
