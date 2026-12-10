package radon.jujutsu_kaisen.client.layer;

import com.geckolib.renderer.base.GeoRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.entity.curse.JogoEntity;

public class JogoEyeLayer extends JJKGeoTextureLayer<JogoEntity> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/jogo_eye.png");

    public JogoEyeLayer(GeoRenderer<JogoEntity, Void, EntityRenderState> renderer) {
        super(renderer, "jogo_eye", RenderTypes::eyes, true);
    }

    @Override
    protected @Nullable Identifier texture(JogoEntity entity) {
        return TEXTURE;
    }
}
