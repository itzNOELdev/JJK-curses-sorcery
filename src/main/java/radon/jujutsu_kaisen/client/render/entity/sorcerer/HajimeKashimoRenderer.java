package radon.jujutsu_kaisen.client.render.entity.sorcerer;


import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.model.entity.HajimeKashimoModel;
import radon.jujutsu_kaisen.entity.sorcerer.HajimeKashimoEntity;

public class HajimeKashimoRenderer extends SkinRenderer<HajimeKashimoEntity, HajimeKashimoModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/hajime_kashimo.png");

    public HajimeKashimoRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new HajimeKashimoModel(pContext.bakeLayer(HajimeKashimoModel.LAYER)), 0.5F);

        this.addJujutsuOverlay();
    }

    @Override
    protected @NotNull Identifier getTexture(HajimeKashimoEntity pEntity, AvatarRenderState state) {
        return TEXTURE;
    }
}
