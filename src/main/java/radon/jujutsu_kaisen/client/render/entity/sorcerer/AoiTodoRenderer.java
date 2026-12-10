package radon.jujutsu_kaisen.client.render.entity.sorcerer;


import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.model.entity.AoiTodoModel;
import radon.jujutsu_kaisen.entity.sorcerer.AoiTodoEntity;

public class AoiTodoRenderer extends SkinRenderer<AoiTodoEntity, AoiTodoModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/aoi_todo.png");

    public AoiTodoRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new AoiTodoModel(pContext.bakeLayer(AoiTodoModel.LAYER)), 0.5F);

        this.addJujutsuOverlay();
    }

    @Override
    protected @NotNull Identifier getTexture(AoiTodoEntity pEntity, AvatarRenderState state) {
        return TEXTURE;
    }
}
