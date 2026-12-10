package radon.jujutsu_kaisen.client.event;

import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.renderer.GeoArmorRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.ability.Ability;
import radon.jujutsu_kaisen.ability.ITransformation;
import radon.jujutsu_kaisen.client.visual.ClientVisualHandler;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;

@EventBusSubscriber(modid = JujutsuKaisen.MOD_ID, value = Dist.CLIENT)
public class TransformationHandler {
    private static final ContextKey<List<ArmorPass>> PASSES = new ContextKey<>(
            Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "transformation_armor"));
    private static HumanoidModel<HumanoidRenderState> armorModel;

    @SubscribeEvent
    public static void bakeArmorModel(EntityRenderersEvent.AddLayers event) {
        armorModel = new HumanoidModel<>(event.getContext().bakeLayer(ModelLayers.PLAYER_ARMOR.chest()));
    }

    public static void extract(LivingEntity entity, AvatarRenderState state) {
        ClientVisualHandler.ClientData client = ClientVisualHandler.get(entity);
        if (client == null || armorModel == null) return;
        List<ITransformation> transformations = new ArrayList<>();
        EnumSet<ITransformation.Part> replaced = EnumSet.noneOf(ITransformation.Part.class);
        for (Ability ability : client.toggled) {
            if (ability instanceof ITransformation transformation) {
                transformations.add(transformation);
                if (transformation.isReplacement()) replaced.add(transformation.getBodyPart());
                ItemStack item = transformation.getItem().getDefaultInstance();
                HumanoidModel.ArmPose pose = IClientItemExtensions.of(item).getArmPose(entity, InteractionHand.MAIN_HAND, item);
                if (pose != null && transformation.getBodyPart() == ITransformation.Part.RIGHT_ARM) state.rightArmPose = pose;
                if (pose != null && transformation.getBodyPart() == ITransformation.Part.LEFT_ARM) state.leftArmPose = pose;
            }
        }
        if (transformations.isEmpty()) return;

        if (replaced.contains(ITransformation.Part.BODY)) {
            hide(state, "head", "hat", "body", "jacket", "right_arm", "right_sleeve", "left_arm", "left_sleeve",
                    "right_leg", "right_pants", "left_leg", "left_pants");
        } else {
            if (replaced.contains(ITransformation.Part.HEAD)) hide(state, "head", "hat");
            if (replaced.contains(ITransformation.Part.RIGHT_ARM)) hide(state, "right_arm", "right_sleeve");
            if (replaced.contains(ITransformation.Part.LEFT_ARM)) hide(state, "left_arm", "left_sleeve");
            if (replaced.contains(ITransformation.Part.LEGS)) hide(state, "right_leg", "right_pants", "left_leg", "left_pants");
        }

        List<ArmorPass> passes = new ArrayList<>();
        for (ITransformation transformation : transformations) {
            float offset = state.skin.model() == PlayerModelType.SLIM ? transformation.getSlimTranslation() : 0.0F;
            if (transformation.getBodyPart() == ITransformation.Part.LEFT_ARM) offset = -offset;
            for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
                if (replaced.contains(ITransformation.Part.BODY) && slot != transformation.getBodyPart().getSlot()
                        && replaced.stream().anyMatch(part -> part != ITransformation.Part.BODY && part.getSlot() == slot)) continue;
                ArmorPass pass = prepare(entity, state, transformation, slot, state.lightCoords, offset);
                if (pass != null) passes.add(pass);
            }
        }
        state.setRenderData(PASSES, passes);
    }

    private static void hide(AvatarRenderState state, String... parts) {
        for (String part : parts) state.overrideModelPartVisibility(part, false);
    }

    public static void submit(PoseStack poses, SubmitNodeCollector collector, HumanoidRenderState state) {
        List<ArmorPass> passes = state.getRenderData(PASSES);
        if (passes == null) return;
        for (ArmorPass pass : passes) pass.submit(poses, collector);
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        AvatarRenderState avatar = event.getPlayerState().avatarRenderState;
        if (minecraft.player == null || avatar == null || !event.getItemStack().isEmpty() || armorModel == null) return;
        var capability = minecraft.player.getCapability(JujutsuCapabilityHandler.INSTANCE);
        if (capability == null) return;

        HumanoidArm arm = event.getHand().asArm(avatar.mainArm);
        ITransformation.Part armPart = arm == HumanoidArm.RIGHT ? ITransformation.Part.RIGHT_ARM : ITransformation.Part.LEFT_ARM;
        for (Ability ability : capability.getAbilityData().getToggled()) {
            if (!(ability instanceof ITransformation transformation) || transformation.getBodyPart() != armPart) continue;
            ArmorPass pass = prepare(minecraft.player, avatar, transformation, EquipmentSlot.CHEST, event.getPackedLight(), 0.0F);
            if (pass == null) continue;

            HumanoidRenderState state = pass.state();
            if (state.swingAnimation == 0) {
                state.rightArmPose = HumanoidModel.ArmPose.EMPTY;
                state.leftArmPose = HumanoidModel.ArmPose.EMPTY;
                state.walkAnimationPos = state.walkAnimationSpeed = state.xRot = state.yRot = state.ageInTicks = 0;
            }
            PoseStack poses = event.getPoseStack();
            float f = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
            float swing = event.getSwingProgress();
            float equip = event.getEquipProgress();
            ItemStack stack = transformation.getItem().getDefaultInstance();
            poses.pushPose();
            poses.translate(f * 0.125F, -0.125F, 0.0F);
            boolean custom = IClientItemExtensions.of(stack).applyForgeHandTransform(
                    poses, event.getPlayerState(), arm, stack, event.getPartialTick(), equip, swing);
            if (!custom) {
        float f1 = Mth.sqrt(swing);
        float f2 = -0.3F * Mth.sin(f1 * Mth.PI);
        float f3 = 0.4F * Mth.sin(f1 * (Mth.PI * 2.0F));
        float f4 = -0.4F * Mth.sin(swing * Mth.PI);
        poses.translate(f * (f2 + 0.64000005F), f3 - 0.6F + equip * -0.6F, f4 - 0.71999997F);

        poses.rotate(Axis.YP.rotationDegrees(f * 45.0F));
        float f5 = Mth.sin(swing * swing * Mth.PI);
        float f6 = Mth.sin(f1 * Mth.PI);
        poses.rotate(Axis.YP.rotationDegrees(f * f6 * 70.0F));
        poses.rotate(Axis.ZP.rotationDegrees(f * f5 * -20.0F));
        poses.translate(f * -1.0F, 3.6F, 3.5F);
        poses.rotate(Axis.ZP.rotationDegrees(f * 120.0F));
        poses.rotate(Axis.XP.rotationDegrees(200.0F));
        poses.rotate(Axis.YP.rotationDegrees(f * -135.0F));
        poses.translate(f * 5.6F, 0.0F, 0.0F);
                if (avatar.skin.model() == PlayerModelType.SLIM) {
                    poses.translate(f * 0.0546875F, 0.0F, 0.0F);
                }
            }
            pass.submit(poses, event.getSubmitNodeCollector());
            poses.popPose();
            if (custom) event.setCanceled(true);
        }
    }

    @SuppressWarnings("unchecked")
    private static <I extends Item & GeoItem> ArmorPass prepare(
            LivingEntity entity, HumanoidRenderState original, ITransformation transformation, EquipmentSlot slot, int light, float offset) {
        ItemStack stack = transformation.getItem().getDefaultInstance();
        if (!(stack.getItem() instanceof GeoItem)) return null;
        // The transformation items all supply GeoArmorRenderer instances backed by HumanoidRenderState.
        var renderer = (GeoArmorRenderer<I, HumanoidRenderState>) GeoRenderProvider.of(stack).getGeoArmorRenderer(stack, slot);
        if (renderer == null) return null;
        HumanoidRenderState state = copyArmorPose(original, light);
        renderer.fillRenderState((I) stack.getItem(), new GeoArmorRenderer.RenderData(stack, slot, entity, armorModel),
                state, original.partialTick);
        return new ArmorPass(renderer, state, offset);
    }

    public static HumanoidRenderState copyArmorPose(HumanoidRenderState original, int light) {
        HumanoidRenderState copy;
        if (original instanceof AvatarRenderState avatar) {
            AvatarRenderState avatarCopy = new AvatarRenderState();
            avatarCopy.skin = avatar.skin;
            copy = avatarCopy;
        } else {
            copy = new HumanoidRenderState();
        }
        copy.lightCoords = light;
        copy.ageInTicks = original.ageInTicks;
        copy.ageScale = original.ageScale;
        copy.xRot = original.xRot;
        copy.yRot = original.yRot;
        copy.walkAnimationPos = original.walkAnimationPos;
        copy.walkAnimationSpeed = original.walkAnimationSpeed;
        copy.swimAmount = original.swimAmount;
        copy.speedValue = original.speedValue;
        copy.swingAnimation = original.swingAnimation;
        copy.currentSwing = original.currentSwing;
        copy.leftArmPose = original.leftArmPose;
        copy.rightArmPose = original.rightArmPose;
        copy.leftHandItemStack = original.leftHandItemStack;
        copy.rightHandItemStack = original.rightHandItemStack;
        copy.mainArm = original.mainArm;
        copy.isUsingItem = original.isUsingItem;
        copy.useItemHand = original.useItemHand;
        copy.ticksUsingItem = original.ticksUsingItem;
        copy.maxCrossbowChargeDuration = original.maxCrossbowChargeDuration;
        copy.isCrouching = original.isCrouching;
        copy.isPassenger = original.isPassenger;
        copy.isFallFlying = original.isFallFlying;
        copy.isVisuallySwimming = original.isVisuallySwimming;
        copy.isInWater = original.isInWater;
        copy.isBaby = original.isBaby;
        copy.setRenderData(radon.jujutsu_kaisen.client.visual.overlay.PerfectBodyOverlay.PERFECT_BODY,
                original.getRenderData(radon.jujutsu_kaisen.client.visual.overlay.PerfectBodyOverlay.PERFECT_BODY));
        return copy;
    }

    public static CameraRenderState cameraState() {
        return Minecraft.getInstance().gameRenderer.gameRenderState().levelRenderState.cameraRenderState;
    }

    private record ArmorPass(GeoArmorRenderer<?, HumanoidRenderState> renderer, HumanoidRenderState state, float offset) {
        void submit(PoseStack poses, SubmitNodeCollector collector) {
            poses.pushPose();
            poses.translate(offset, 0.0F, 0.0F);
            renderer.performRenderPass(state, poses, collector, cameraState(), null);
            poses.popPose();
        }
    }
}
