package radon.jujutsu_kaisen.client.render.entity.sorcerer;


import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.model.entity.WindowModel;
import radon.jujutsu_kaisen.entity.sorcerer.WindowEntity;

public class WindowRenderer extends SkinRenderer<WindowEntity, WindowModel> {
    public WindowRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new WindowModel(pContext.bakeLayer(WindowModel.LAYER)), 0.5F);

        this.addJujutsuOverlay();
    }

    @Override
    protected @NotNull Identifier getTexture(WindowEntity pEntity, AvatarRenderState state) {
        return Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, String.format("textures/entity/window_%d.png", pEntity.getVariant()));
    }
}

