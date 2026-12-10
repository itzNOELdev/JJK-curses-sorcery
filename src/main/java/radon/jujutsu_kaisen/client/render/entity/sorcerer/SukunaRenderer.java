package radon.jujutsu_kaisen.client.render.entity.sorcerer;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import radon.jujutsu_kaisen.client.layer.SukunaMarkingsLayer;
import radon.jujutsu_kaisen.entity.sorcerer.SukunaEntity;

public class SukunaRenderer extends SkinRenderer<SukunaEntity, PlayerModel> {
    public SukunaRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel(context.bakeLayer(ModelLayers.PLAYER), false),
                new PlayerModel(context.bakeLayer(ModelLayers.PLAYER_SLIM), true), 0.5F);
        this.addLayer(new SukunaMarkingsLayer<>(this));
        this.addJujutsuOverlay();
    }

    @Override
    protected Identifier getTexture(SukunaEntity entity, AvatarRenderState state) {
        var profile = entity.getPlayer();
        if (profile.isPresent()) {
            state.skin = getPlayerSkin(profile.get());
        } else if (entity.getEntity() != entity.getType()) {
            Entity vessel = entity.getEntity().create(entity.level(), EntitySpawnReason.LOAD);
            if (vessel instanceof LivingEntity living) {
                EntityRenderer<? super LivingEntity, ?> renderer = this.entityRenderDispatcher.getRenderer(living);
                if (renderer instanceof LivingEntityRenderer<?, ?, ?> livingRenderer) {
                    return getVesselTexture(livingRenderer, living, state);
                }
            }
        }
        return state.skin.body().texturePath();
    }

    @SuppressWarnings("unchecked")
    private static <S extends LivingEntityRenderState> Identifier getVesselTexture(
            LivingEntityRenderer<?, S, ?> renderer, LivingEntity vessel, AvatarRenderState state) {
        var vesselRenderer = (LivingEntityRenderer<LivingEntity, S, ?>) renderer;
        S vesselState = vesselRenderer.createRenderState(vessel, state.partialTick);
        if (vesselState instanceof AvatarRenderState avatar) {
            state.skin = avatar.skin;
        }
        return vesselRenderer.getTextureLocation(vesselState);
    }
}
