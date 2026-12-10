package radon.jujutsu_kaisen.client.render.entity.sorcerer;


import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.model.entity.MakiZeninModel;
import radon.jujutsu_kaisen.entity.sorcerer.MakiZeninEntity;

public class MakiZeninRenderer extends SkinRenderer<MakiZeninEntity, MakiZeninModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/maki_zenin.png");

    public MakiZeninRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new MakiZeninModel(pContext.bakeLayer(MakiZeninModel.LAYER)), 0.5F);

        this.addJujutsuOverlay();
    }

    @Override
    protected @NotNull Identifier getTexture(MakiZeninEntity pEntity, AvatarRenderState state) {
        return TEXTURE;
    }
}
