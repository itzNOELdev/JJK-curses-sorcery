package radon.jujutsu_kaisen.client.render.entity.sorcerer;


import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.model.entity.YujiItadoriModel;
import radon.jujutsu_kaisen.entity.sorcerer.YujiItadoriEntity;

public class YujiItadoriRenderer extends SkinRenderer<YujiItadoriEntity, YujiItadoriModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/yuji_itadori.png");

    public YujiItadoriRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new YujiItadoriModel(pContext.bakeLayer(YujiItadoriModel.LAYER)), 0.5F);

        this.addJujutsuOverlay();
    }

    @Override
    protected @NotNull Identifier getTexture(YujiItadoriEntity pEntity, AvatarRenderState state) {
        return TEXTURE;
    }
}
