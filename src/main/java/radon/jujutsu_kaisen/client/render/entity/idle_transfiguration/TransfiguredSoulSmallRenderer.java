package radon.jujutsu_kaisen.client.render.entity.idle_transfiguration;


import com.geckolib.constant.dataticket.DataTicket;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.render.entity.HeadTrackingGeoEntityRenderer;
import radon.jujutsu_kaisen.entity.idle_transfiguration.TransfiguredSoulSmallEntity;
import com.geckolib.model.DefaultedEntityGeoModel;

public class TransfiguredSoulSmallRenderer extends HeadTrackingGeoEntityRenderer<TransfiguredSoulSmallEntity> {

    private static final DataTicket<String> TEXTURE_SUFFIX = DataTicket.create("jujutsu_kaisen:transfigured_soul_small_renderer_texture_suffix", String.class);
    public TransfiguredSoulSmallRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new DefaultedEntityGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "transfigured_soul_small")));
    }

    @Override
    public void addRenderData(TransfiguredSoulSmallEntity animatable, Void related, EntityRenderState state, float partialTick) {
        super.addRenderData(animatable, related, state, partialTick);
        state.addGeckolibData(TEXTURE_SUFFIX, "_" + (animatable.getVariant().ordinal() + 1));
    }

    @Override
    public @NotNull Identifier getTextureLocation(EntityRenderState state) {
        Identifier key = super.getTextureLocation(state);
        String suffix = state.getOrDefaultGeckolibData(TEXTURE_SUFFIX, "");
        return key.withPath(path -> path.replace(".png", suffix + ".png"));
    }
}
