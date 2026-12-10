package radon.jujutsu_kaisen.client.render.entity.sorcerer;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import radon.jujutsu_kaisen.client.layer.JJKOverlayLayer;
import radon.jujutsu_kaisen.client.model.SkinModel;

public abstract class SkinRenderer<T extends Mob, M extends PlayerModel> extends MobRenderer<T, AvatarRenderState, M> {
    private final M wideModel;
    private final M slimModel;

    protected SkinRenderer(EntityRendererProvider.Context context, M model, float shadow) {
        this(context, model, model, shadow);
    }

    protected SkinRenderer(EntityRendererProvider.Context context, M wideModel, M slimModel, float shadow) {
        super(context, wideModel, shadow);
        this.wideModel = wideModel;
        this.slimModel = slimModel;
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache(), CustomHeadLayer.Transforms.DEFAULT));
        this.addLayer(new WingsLayer<>(this, context.getModelSet(), context.getEquipmentRenderer()));
        this.addLayer(new ItemInHandLayer<>(this));
        ArmorModelSet<HumanoidModel<AvatarRenderState>> armor = ArmorModelSet.bake(
                ModelLayers.PLAYER_ARMOR, context.getModelSet(), HumanoidModel::new);
        this.addLayer(new HumanoidArmorLayer<>(this, armor, context.getEquipmentRenderer()));
    }

    protected final void addJujutsuOverlay() {
        this.addLayer(new JJKOverlayLayer<>(this, this::getTextureLocation));
    }

    @Override
    public AvatarRenderState createRenderState() {
        return new SkinRenderState();
    }

    @Override
    public void extractRenderState(T entity, AvatarRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTick, this.itemModelResolver);
        state.rightArmPose = SkinModel.armPose(entity, InteractionHand.MAIN_HAND);
        state.leftArmPose = SkinModel.armPose(entity, InteractionHand.OFF_HAND);
        ((SkinRenderState) state).texture = this.getTexture(entity, state);
    }

    @Override
    public void submit(AvatarRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        this.model = state.skin.model() == PlayerModelType.SLIM ? this.slimModel : this.wideModel;
        super.submit(state, poseStack, collector, camera);
    }

    @Override
    public Identifier getTextureLocation(AvatarRenderState state) {
        return ((SkinRenderState) state).texture;
    }

    protected abstract Identifier getTexture(T entity, AvatarRenderState state);

    protected static PlayerSkin getPlayerSkin(GameProfile profile) {
        var connection = Minecraft.getInstance().getConnection();
        PlayerInfo info = connection == null ? null : connection.getPlayerInfo(profile.id());
        return info == null ? DefaultPlayerSkin.get(profile.id()) : info.getSkin();
    }

    private static final class SkinRenderState extends AvatarRenderState {
        private Identifier texture;
    }
}
