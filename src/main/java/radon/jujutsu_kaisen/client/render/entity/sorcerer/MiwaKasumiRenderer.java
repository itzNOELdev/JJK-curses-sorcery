package radon.jujutsu_kaisen.client.render.entity.sorcerer;


import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.model.entity.MiwaKasumiModel;
import radon.jujutsu_kaisen.entity.sorcerer.MiwaKasumiEntity;

public class MiwaKasumiRenderer extends SkinRenderer<MiwaKasumiEntity, MiwaKasumiModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/miwa_kasumi.png");

    public MiwaKasumiRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new MiwaKasumiModel(pContext.bakeLayer(MiwaKasumiModel.LAYER)), 0.5F);

        this.addJujutsuOverlay();
    }

    @Override
    protected @NotNull Identifier getTexture(MiwaKasumiEntity pEntity, AvatarRenderState state) {
        return TEXTURE;
    }
}
