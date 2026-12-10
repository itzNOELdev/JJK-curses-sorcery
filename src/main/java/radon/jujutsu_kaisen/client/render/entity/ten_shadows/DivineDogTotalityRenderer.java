package radon.jujutsu_kaisen.client.render.entity.ten_shadows;


import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.render.entity.HeadTrackingGeoEntityRenderer;
import radon.jujutsu_kaisen.entity.ten_shadows.DivineDogTotalityEntity;
import com.geckolib.model.DefaultedEntityGeoModel;

public class DivineDogTotalityRenderer extends HeadTrackingGeoEntityRenderer<DivineDogTotalityEntity> {
    public DivineDogTotalityRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new DefaultedEntityGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "divine_dog_totality")));
    }
}
