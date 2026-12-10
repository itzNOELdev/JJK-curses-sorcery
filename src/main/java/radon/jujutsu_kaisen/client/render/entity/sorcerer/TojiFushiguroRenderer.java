package radon.jujutsu_kaisen.client.render.entity.sorcerer;


import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.model.entity.TojiFushiguroModel;
import radon.jujutsu_kaisen.entity.sorcerer.TojiFushiguroEntity;

public class TojiFushiguroRenderer extends SkinRenderer<TojiFushiguroEntity, TojiFushiguroModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/toji_fushiguro.png");

    public TojiFushiguroRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new TojiFushiguroModel(pContext.bakeLayer(TojiFushiguroModel.LAYER)), 0.5F);

        this.addJujutsuOverlay();
    }

    @Override
    protected @NotNull Identifier getTexture(TojiFushiguroEntity pEntity, AvatarRenderState state) {
        return TEXTURE;
    }
}
