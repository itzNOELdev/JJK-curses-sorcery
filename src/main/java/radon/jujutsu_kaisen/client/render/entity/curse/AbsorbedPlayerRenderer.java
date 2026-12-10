package radon.jujutsu_kaisen.client.render.entity.curse;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.client.render.entity.sorcerer.SkinRenderer;
import radon.jujutsu_kaisen.entity.curse.AbsorbedPlayerEntity;

public class AbsorbedPlayerRenderer extends SkinRenderer<AbsorbedPlayerEntity, PlayerModel> {
    public AbsorbedPlayerRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel(context.bakeLayer(ModelLayers.PLAYER), false),
                new PlayerModel(context.bakeLayer(ModelLayers.PLAYER_SLIM), true), 0.5F);
        this.addJujutsuOverlay();
    }

    @Override
    protected Identifier getTexture(AbsorbedPlayerEntity entity, AvatarRenderState state) {
        state.skin = getPlayerSkin(entity.getPlayer());
        return state.skin.body().texturePath();
    }
}
