package radon.jujutsu_kaisen.client.layer;

import com.geckolib.renderer.base.GeoRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.entity.curse.JogoatEntity;

public class JogoatEyeLayer extends JJKGeoTextureLayer<JogoatEntity> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/jogoat_eye.png");

    public JogoatEyeLayer(GeoRenderer<JogoatEntity, Void, EntityRenderState> renderer) {
        super(renderer, "jogoat_eye", RenderTypes::eyes, true);
    }

    @Override
    protected @Nullable Identifier texture(JogoatEntity entity) {
        return TEXTURE;
    }
}
