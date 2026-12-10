package radon.jujutsu_kaisen.client.layer;

import com.geckolib.renderer.base.GeoRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.entity.curse.DinoCurseEntity;

public class DinoCurseFoliageLayer extends JJKGeoTextureLayer<DinoCurseEntity> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/dino_curse_foliage.png");

    public DinoCurseFoliageLayer(GeoRenderer<DinoCurseEntity, Void, EntityRenderState> renderer) {
        super(renderer, "dino_curse_foliage", RenderTypes::entityTranslucent, false);
    }

    @Override
    protected @Nullable Identifier texture(DinoCurseEntity entity) {
        return TEXTURE;
    }
}
