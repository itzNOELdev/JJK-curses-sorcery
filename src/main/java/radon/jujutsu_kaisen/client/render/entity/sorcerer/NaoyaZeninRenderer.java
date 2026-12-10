package radon.jujutsu_kaisen.client.render.entity.sorcerer;


import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.model.entity.NaoyaZeninModel;
import radon.jujutsu_kaisen.entity.sorcerer.NaoyaZeninEntity;

public class NaoyaZeninRenderer extends SkinRenderer<NaoyaZeninEntity, NaoyaZeninModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/naoya_zenin.png");

    public NaoyaZeninRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new NaoyaZeninModel(pContext.bakeLayer(NaoyaZeninModel.LAYER)), 0.5F);

        this.addJujutsuOverlay();
    }

    @Override
    protected @NotNull Identifier getTexture(NaoyaZeninEntity pEntity, AvatarRenderState state) {
        return TEXTURE;
    }
}
