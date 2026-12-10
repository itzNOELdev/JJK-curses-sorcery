package radon.jujutsu_kaisen.client.render.entity.curse;


import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.layer.JogoEyeLayer;
import radon.jujutsu_kaisen.client.render.entity.HeadTrackingGeoEntityRenderer;
import radon.jujutsu_kaisen.entity.curse.JogoEntity;
import com.geckolib.model.DefaultedEntityGeoModel;

public class JogoRenderer extends HeadTrackingGeoEntityRenderer<JogoEntity> {
    public JogoRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new DefaultedEntityGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "jogo")));

        this.withRenderLayer(new JogoEyeLayer(this));
    }
}
