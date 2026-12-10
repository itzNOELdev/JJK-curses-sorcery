package radon.jujutsu_kaisen.client.render.entity.sorcerer;


import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.model.entity.YutaOkkotsuModel;
import radon.jujutsu_kaisen.entity.sorcerer.YutaOkkotsuEntity;

public class YutaOkkotsuRenderer extends SkinRenderer<YutaOkkotsuEntity, YutaOkkotsuModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/yuta_okkotsu.png");

    public YutaOkkotsuRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new YutaOkkotsuModel(pContext.bakeLayer(YutaOkkotsuModel.LAYER)), 0.5F);

        this.addJujutsuOverlay();
    }

    @Override
    protected @NotNull Identifier getTexture(YutaOkkotsuEntity pEntity, AvatarRenderState state) {
        return TEXTURE;
    }
}
