package radon.jujutsu_kaisen.client.render.entity.sorcerer;


import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.model.entity.SuguruGetoModel;
import radon.jujutsu_kaisen.entity.sorcerer.SuguruGetoEntity;

public class SuguruGetoRenderer extends SkinRenderer<SuguruGetoEntity, SuguruGetoModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/suguru_geto.png");

    public SuguruGetoRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new SuguruGetoModel(pContext.bakeLayer(SuguruGetoModel.LAYER)), 0.5F);

        this.addJujutsuOverlay();
    }

    @Override
    protected @NotNull Identifier getTexture(SuguruGetoEntity pEntity, AvatarRenderState state) {
        return TEXTURE;
    }
}
