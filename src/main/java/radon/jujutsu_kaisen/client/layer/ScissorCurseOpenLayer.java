package radon.jujutsu_kaisen.client.layer;

import com.geckolib.renderer.base.GeoRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.entity.curse.KuchisakeOnnaEntity;

public class ScissorCurseOpenLayer extends JJKGeoTextureLayer<KuchisakeOnnaEntity> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/kuchisake_onna_open.png");

    public ScissorCurseOpenLayer(GeoRenderer<KuchisakeOnnaEntity, Void, EntityRenderState> renderer) {
        super(renderer, "scissor_curse_open", RenderTypes::entityCutout, false);
    }

    @Override
    protected @Nullable Identifier texture(KuchisakeOnnaEntity entity) {
        return entity.isOpen() ? TEXTURE : null;
    }
}
