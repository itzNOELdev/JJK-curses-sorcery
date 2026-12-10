package radon.jujutsu_kaisen.client.layer;

import com.geckolib.renderer.base.GeoRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.entity.sorcerer.HeianSukunaEntity;

public class HeianSukunaEyesLayer extends JJKGeoTextureLayer<HeianSukunaEntity> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/heian_sukuna_eyes.png");

    public HeianSukunaEyesLayer(GeoRenderer<HeianSukunaEntity, Void, EntityRenderState> renderer) {
        super(renderer, "heian_sukuna_eyes", RenderTypes::eyes, true);
    }

    @Override
    protected @Nullable Identifier texture(HeianSukunaEntity entity) {
        return TEXTURE;
    }
}
