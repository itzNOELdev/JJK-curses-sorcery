package radon.jujutsu_kaisen.client.layer;

import com.geckolib.renderer.base.GeoRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.visual.ClientVisualHandler;
import radon.jujutsu_kaisen.entity.sorcerer.HeianSukunaEntity;

public class HeianSukunaMouthLayer extends JJKGeoTextureLayer<HeianSukunaEntity> {
    public HeianSukunaMouthLayer(GeoRenderer<HeianSukunaEntity, Void, EntityRenderState> renderer) {
        super(renderer, "heian_sukuna_mouth", RenderTypes::entityCutout, false);
    }

    @Override
    protected @Nullable Identifier texture(HeianSukunaEntity entity) {
        ClientVisualHandler.ClientData data = ClientVisualHandler.get(entity);
        return data == null ? null : Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/overlay/sukuna_mouth_%d.png".formatted(data.mouth + 1));
    }
}
