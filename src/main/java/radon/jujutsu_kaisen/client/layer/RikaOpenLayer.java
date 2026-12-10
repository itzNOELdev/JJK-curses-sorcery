package radon.jujutsu_kaisen.client.layer;

import com.geckolib.renderer.base.GeoRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.entity.curse.RikaEntity;

public class RikaOpenLayer extends JJKGeoTextureLayer<RikaEntity> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/rika_open.png");

    public RikaOpenLayer(GeoRenderer<RikaEntity, Void, EntityRenderState> renderer) {
        super(renderer, "rika_open", RenderTypes::entityCutout, false);
    }

    @Override
    protected @Nullable Identifier texture(RikaEntity entity) {
        return entity.isOpen() ? TEXTURE : null;
    }
}
