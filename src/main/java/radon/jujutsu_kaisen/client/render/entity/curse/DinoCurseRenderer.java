package radon.jujutsu_kaisen.client.render.entity.curse;


import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.layer.DinoCurseEyesLayer;
import radon.jujutsu_kaisen.client.layer.DinoCurseFoliageLayer;
import radon.jujutsu_kaisen.client.layer.DinoCurseTeethLayer;
import radon.jujutsu_kaisen.client.render.entity.HeadTrackingGeoEntityRenderer;
import radon.jujutsu_kaisen.entity.curse.DinoCurseEntity;
import com.geckolib.model.DefaultedEntityGeoModel;

public class DinoCurseRenderer extends HeadTrackingGeoEntityRenderer<DinoCurseEntity> {
    public DinoCurseRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new DefaultedEntityGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "dino_curse")));

        this.withRenderLayer(new DinoCurseEyesLayer(this));
        this.withRenderLayer(new DinoCurseTeethLayer(this));
        this.withRenderLayer(new DinoCurseFoliageLayer(this));
    }
}
