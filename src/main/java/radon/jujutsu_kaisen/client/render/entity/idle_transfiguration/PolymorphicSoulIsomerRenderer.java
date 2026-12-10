package radon.jujutsu_kaisen.client.render.entity.idle_transfiguration;


import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.render.entity.HeadTrackingGeoEntityRenderer;
import radon.jujutsu_kaisen.entity.idle_transfiguration.PolymorphicSoulIsomerEntity;
import com.geckolib.model.DefaultedEntityGeoModel;

public class PolymorphicSoulIsomerRenderer extends HeadTrackingGeoEntityRenderer<PolymorphicSoulIsomerEntity> {
    public PolymorphicSoulIsomerRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new DefaultedEntityGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "polymorphic_soul_isomer")));
    }
}
