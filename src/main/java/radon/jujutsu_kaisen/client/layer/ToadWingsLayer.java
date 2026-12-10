package radon.jujutsu_kaisen.client.layer;

import com.geckolib.renderer.base.GeoRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.entity.ten_shadows.ToadEntity;

public class ToadWingsLayer extends JJKGeoTextureLayer<ToadEntity> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/toad_wings.png");

    public ToadWingsLayer(GeoRenderer<ToadEntity, Void, EntityRenderState> renderer) {
        super(renderer, "toad_wings", RenderTypes::entityCutout, false);
    }

    @Override
    protected @Nullable Identifier texture(ToadEntity entity) {
        return entity.hasWings() ? TEXTURE : null;
    }
}
