package radon.jujutsu_kaisen.client.render.entity.sorcerer;


import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.model.entity.SatoruGojoModel;
import radon.jujutsu_kaisen.entity.sorcerer.SatoruGojoEntity;

public class SatoruGojoRenderer extends SkinRenderer<SatoruGojoEntity, SatoruGojoModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/satoru_gojo.png");

    public SatoruGojoRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new SatoruGojoModel(pContext.bakeLayer(SatoruGojoModel.LAYER)), 0.5F);

        this.addJujutsuOverlay();
    }

    @Override
    protected @NotNull Identifier getTexture(SatoruGojoEntity pEntity, AvatarRenderState state) {
        return TEXTURE;
    }
}
