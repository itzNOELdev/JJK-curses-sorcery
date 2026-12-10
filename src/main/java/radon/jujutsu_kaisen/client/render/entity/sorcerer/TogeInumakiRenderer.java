package radon.jujutsu_kaisen.client.render.entity.sorcerer;


import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.model.entity.TogeInumakiModel;
import radon.jujutsu_kaisen.entity.sorcerer.TogeInumakiEntity;

public class TogeInumakiRenderer extends SkinRenderer<TogeInumakiEntity, TogeInumakiModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/toge_inumaki.png");

    public TogeInumakiRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new TogeInumakiModel(pContext.bakeLayer(TogeInumakiModel.LAYER)), 0.5F);

        this.addJujutsuOverlay();
    }

    @Override
    protected @NotNull Identifier getTexture(TogeInumakiEntity pEntity, AvatarRenderState state) {
        return TEXTURE;
    }
}
