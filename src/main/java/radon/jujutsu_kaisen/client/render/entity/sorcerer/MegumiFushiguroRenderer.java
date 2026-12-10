package radon.jujutsu_kaisen.client.render.entity.sorcerer;


import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.model.entity.MegumiFushiguroModel;
import radon.jujutsu_kaisen.entity.sorcerer.MegumiFushiguroEntity;

public class MegumiFushiguroRenderer extends SkinRenderer<MegumiFushiguroEntity, MegumiFushiguroModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/megumi_fushiguro.png");

    public MegumiFushiguroRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new MegumiFushiguroModel(pContext.bakeLayer(MegumiFushiguroModel.LAYER)), 0.5F);

        this.addJujutsuOverlay();
    }

    @Override
    protected @NotNull Identifier getTexture(MegumiFushiguroEntity pEntity, AvatarRenderState state) {
        return TEXTURE;
    }
}
