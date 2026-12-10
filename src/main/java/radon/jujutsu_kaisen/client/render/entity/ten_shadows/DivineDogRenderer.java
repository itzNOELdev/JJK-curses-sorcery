package radon.jujutsu_kaisen.client.render.entity.ten_shadows;


import com.geckolib.constant.dataticket.DataTicket;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.render.entity.HeadTrackingGeoEntityRenderer;
import radon.jujutsu_kaisen.entity.ten_shadows.DivineDogEntity;
import com.geckolib.model.DefaultedEntityGeoModel;

public class DivineDogRenderer extends HeadTrackingGeoEntityRenderer<DivineDogEntity> {

    private static final DataTicket<String> TEXTURE_SUFFIX = DataTicket.create("jujutsu_kaisen:divine_dog_renderer_texture_suffix", String.class);
    public DivineDogRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new DefaultedEntityGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "divine_dog")));
    }

    @Override
    public void addRenderData(DivineDogEntity animatable, Void related, EntityRenderState state, float partialTick) {
        super.addRenderData(animatable, related, state, partialTick);
        state.addGeckolibData(TEXTURE_SUFFIX, "_" + animatable.getVariant().name().toLowerCase(java.util.Locale.ROOT));
    }

    @Override
    public @NotNull Identifier getTextureLocation(EntityRenderState state) {
        Identifier key = super.getTextureLocation(state);
        String suffix = state.getOrDefaultGeckolibData(TEXTURE_SUFFIX, "");
        return key.withPath(path -> path.replace(".png", suffix + ".png"));
    }
}
