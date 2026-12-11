package radon.jujutsu_kaisen.client.render.entity.sorcerer;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import radon.jujutsu_kaisen.client.layer.SukunaMarkingsLayer;
import radon.jujutsu_kaisen.entity.sorcerer.SukunaEntity;

import java.util.Map;
import java.util.WeakHashMap;

public class SukunaRenderer extends SkinRenderer<SukunaEntity, PlayerModel> {
    private final Map<SukunaEntity, LivingEntity> vessels = new WeakHashMap<>();

    public SukunaRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel(context.bakeLayer(ModelLayers.PLAYER), false),
                new PlayerModel(context.bakeLayer(ModelLayers.PLAYER_SLIM), true), 0.5F);
        this.addLayer(new SukunaMarkingsLayer<>(this));
        this.addJujutsuOverlay();
    }

    @Override
    protected Identifier getTexture(SukunaEntity entity, AvatarRenderState state) {
        var profile = entity.getPlayer();
        EntityType<?> type = entity.getEntity();
        if (profile.isPresent()) {
            state.skin = getPlayerSkin(profile.get());
        } else if (type != null && type != entity.getType()) {
            LivingEntity vessel = this.vessels.get(entity);
            if (vessel == null || vessel.getType() != type) {
                // Built once per Sukuna rather than every frame: constructing a mob also builds its goals and data.
                vessel = type.create(entity.level(), EntitySpawnReason.LOAD) instanceof LivingEntity living ? living : null;
                if (vessel != null) this.vessels.put(entity, vessel);
            }
            if (vessel != null) {
                EntityRenderer<? super LivingEntity, ?> renderer = this.entityRenderDispatcher.getRenderer(vessel);
                if (renderer instanceof LivingEntityRenderer<?, ?, ?> livingRenderer) {
                    return getVesselTexture(livingRenderer, vessel, state);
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
