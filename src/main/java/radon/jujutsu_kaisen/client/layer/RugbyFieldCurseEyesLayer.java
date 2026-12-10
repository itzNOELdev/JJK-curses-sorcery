package radon.jujutsu_kaisen.client.layer;

import com.geckolib.renderer.base.GeoRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.entity.curse.RugbyFieldCurseEntity;

public class RugbyFieldCurseEyesLayer extends JJKGeoTextureLayer<RugbyFieldCurseEntity> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/rugby_field_curse_eyes.png");

    public RugbyFieldCurseEyesLayer(GeoRenderer<RugbyFieldCurseEntity, Void, EntityRenderState> renderer) {
        super(renderer, "rugby_field_curse_eyes", RenderTypes::eyes, true);
    }

    @Override
    protected @Nullable Identifier texture(RugbyFieldCurseEntity entity) {
        return TEXTURE;
    }
}
