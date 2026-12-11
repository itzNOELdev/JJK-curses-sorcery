package radon.jujutsu_kaisen.client.visual.overlay;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.context.ContextKey;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.ability.Ability;
import radon.jujutsu_kaisen.ability.ITransformation;
import radon.jujutsu_kaisen.client.visual.ClientVisualHandler;
import radon.jujutsu_kaisen.client.visual.base.IOverlay;
import radon.jujutsu_kaisen.data.sorcerer.Trait;
import top.theillusivec4.curios.api.CuriosApi;

public class PerfectBodyOverlay implements IOverlay {
    public static final ContextKey<Boolean> PERFECT_BODY = new ContextKey<>(
            Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "perfect_body_arms"));
    private static final RenderType[] MOUTH_RENDER_TYPES = new RenderType[4];

    private static RenderType getMouthRenderType(int mouthIndex) {
        if (mouthIndex >= 0 && mouthIndex < MOUTH_RENDER_TYPES.length) {
            RenderType cached = MOUTH_RENDER_TYPES[mouthIndex];
            if (cached == null) {
                cached = RenderTypes.entityCutout(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID,
                        "textures/overlay/mouth_" + (mouthIndex + 1) + ".png"));
                MOUTH_RENDER_TYPES[mouthIndex] = cached;
            }
            return cached;
        }
        return RenderTypes.entityCutout(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID,
                "textures/overlay/mouth_" + (mouthIndex + 1) + ".png"));
    }

    public static void extractPose(LivingEntity entity, HumanoidRenderState state) {
        ClientVisualHandler.ClientData client = ClientVisualHandler.get(entity);
        if (client != null && shouldRenderExtraArms(entity, client)) state.setRenderData(PERFECT_BODY, true);
    }

    public static boolean shouldRenderExtraArms(LivingEntity entity, ClientVisualHandler.ClientData client) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == entity && minecraft.options.getCameraType() == CameraType.FIRST_PERSON) return false;
        for (Ability ability : client.toggled) {
            if (ability instanceof ITransformation transformation
                    && transformation.getBodyPart() == ITransformation.Part.BODY && transformation.isReplacement()) return false;
        }
        return client.traits.contains(Trait.PERFECT_BODY);
    }

    @Override
    public boolean isValid(LivingEntity entity, ClientVisualHandler.ClientData client) {
        return shouldRenderExtraArms(entity, client);
    }

    @Override
    public Submission extract(LivingEntity entity, ClientVisualHandler.ClientData client) {
        var mouth = getMouthRenderType(client.mouth);
        var rightHand = new ItemStackRenderState();
        var leftHand = new ItemStackRenderState();
        var resolver = Minecraft.getInstance().getItemModelResolver();
        CuriosApi.getCuriosInventory(entity).ifPresent(inventory -> {
            inventory.findCurio("right_hand", 0).ifPresent(result ->
                    resolver.updateForLiving(rightHand, result.stack(), ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, entity));
            inventory.findCurio("left_hand", 0).ifPresent(result ->
                    resolver.updateForLiving(leftHand, result.stack(), ItemDisplayContext.THIRD_PERSON_LEFT_HAND, entity));
        });

        return (state, texture, model, poses, collector, light) -> {
            collector.submitModel(model, state, poses, mouth, light, OverlayTexture.NO_OVERLAY, 0);

            poses.pushPose();
            poses.translate(0.0F, 0.2F, 0.0F);
            HumanoidModel.ArmPose rightPose = state.rightArmPose;
            HumanoidModel.ArmPose leftPose = state.leftArmPose;
            try {
                state.rightArmPose = HumanoidModel.ArmPose.EMPTY;
                state.leftArmPose = HumanoidModel.ArmPose.EMPTY;
                model.setupAnim(state);
                if (state.swingAnimation <= 0) {
                    model.rightArm.xRot = model.rightArm.xRot * 0.5F + Mth.PI * 0.1F;
                    model.leftArm.xRot = model.leftArm.xRot * 0.5F + Mth.PI * 0.1F;
                }
                model.rightArm.zRot = model.rightArm.zRot * 1.5F - Mth.PI * 0.125F;
                model.leftArm.zRot = model.leftArm.zRot * 0.5F + Mth.PI * 0.025F;

                PartPose right = model.rightArm.storePose();
                PartPose left = model.leftArm.storePose();
                collector.submitCustomGeometry(poses, RenderTypes.entityCutout(texture), (pose, buffer) -> {
                    PoseStack armPoses = new PoseStack();
                    armPoses.last().set(pose);
                    drawArm(model.rightArm, right, armPoses, buffer, light);
                    drawArm(model.leftArm, left, armPoses, buffer, light);
                });

                if (state.isBaby) {
                    poses.translate(0.0F, 0.75F, 0.0F);
                    poses.scale(0.5F, 0.5F, 0.5F);
                }
                submitItem(rightHand, HumanoidArm.RIGHT, state, model, poses, collector, light);
                submitItem(leftHand, HumanoidArm.LEFT, state, model, poses, collector, light);
            } finally {
                state.rightArmPose = rightPose;
                state.leftArmPose = leftPose;
                model.setupAnim(state);
                poses.popPose();
            }
        };
    }

    private static void drawArm(ModelPart arm, PartPose pose, PoseStack poses, com.mojang.blaze3d.vertex.VertexConsumer buffer, int light) {
        PartPose saved = arm.storePose();
        boolean visible = arm.visible;
        try {
            arm.loadPose(pose);
            arm.visible = true;
            arm.render(poses, buffer, light, OverlayTexture.NO_OVERLAY);
        } finally {
            arm.loadPose(saved);
            arm.visible = visible;
        }
    }

    private static void submitItem(ItemStackRenderState item, HumanoidArm arm, AvatarRenderState state, PlayerModel model,
                                   PoseStack poses, SubmitNodeCollector collector, int light) {
        if (item.isEmpty()) return;
        poses.pushPose();
        model.translateToHand(state, arm, poses);
        poses.rotate(Axis.XP.rotationDegrees(-90.0F));
        poses.rotate(Axis.YP.rotationDegrees(180.0F));
        poses.translate(arm == HumanoidArm.RIGHT ? 0.0625F : -0.0625F, 0.125F, -0.625F);
        item.submit(poses, collector, light, OverlayTexture.NO_OVERLAY, 0);
        poses.popPose();
    }
}
