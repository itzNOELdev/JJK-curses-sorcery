package radon.jujutsu_kaisen.client;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.block.fluid.JJKFluidTypes;
import radon.jujutsu_kaisen.client.render.item.*;
import radon.jujutsu_kaisen.client.render.item.armor.*;
import radon.jujutsu_kaisen.item.registry.JJKItems;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.renderer.GeoItemRenderer;

import java.util.function.Supplier;

@EventBusSubscriber(modid = JujutsuKaisen.MOD_ID, value = Dist.CLIENT)
public final class JJKClientExtensions {
    private JJKClientExtensions() {
    }

    @SubscribeEvent
    public static void register(RegisterClientExtensionsEvent event) {
        event.registerItem(itemRenderer(PlayfulCloudRenderer::new), JJKItems.PLAYFUL_CLOUD);
        event.registerItem(itemRenderer(SplitSoulKatanaRenderer::new), JJKItems.SPLIT_SOUL_KATANA);
        event.registerItem(itemRenderer(DragonBoneRenderer::new), JJKItems.DRAGON_BONE);
        event.registerItem(itemRenderer(ChainOfAThousandMilesRenderer::new), JJKItems.CHAIN_OF_A_THOUSAND_MILES);
        event.registerItem(itemRenderer(NyoiStaffRenderer::new), JJKItems.NYOI_STAFF);
        event.registerItem(itemRenderer(KamutokeDaggerRenderer::new), JJKItems.KAMUTOKE_DAGGER);
        event.registerItem(itemRenderer(HitenStaffRenderer::new), JJKItems.HITEN_STAFF);
        event.registerItem(itemRenderer(PolearmStaffRenderer::new), JJKItems.POLEARM_STAFF);
        event.registerItem(itemRenderer(SteelGauntletRenderer::new), JJKItems.STEEL_GAUNTLET);
        event.registerItem(itemRenderer(KatanaRenderer::new), JJKItems.GREEN_HANDLE_KATANA, JJKItems.RED_HANDLE_KATANA,
                JJKItems.MIMICRY_KATANA_BLACK, JJKItems.MIMICRY_KATANA_WHITE);
        event.registerItem(itemRenderer(JetBlackShadowSwordRenderer::new), JJKItems.JET_BLACK_SHADOW_SWORD);

        event.registerItem(new ArmorRendererExtension(InstantSpiritBodyOfDistortedKillingRenderer::new, "instant_spirit_body_of_distorted_killing"), JJKItems.INSTANT_SPIRIT_BODY_OF_DISTORTED_KILLING);
        event.registerItem(new ArmorRendererExtension(ArmBladeRenderer::new, "arm_blade"), JJKItems.ARM_BLADE);
        event.registerItem(new GunExtension(), JJKItems.GUN);
        event.registerItem(new ArmorRendererExtension(HorseLegsRenderer::new, "horse_legs"), JJKItems.HORSE_LEGS);
        event.registerItem(new ArmorRendererExtension(WingsRenderer::new, "wings"), JJKItems.WINGS);
        event.registerItem(new ArmorRendererExtension(InventoryCurseRenderer::new), JJKItems.INVENTORY_CURSE);
        event.registerItem(new ArmorRendererExtension(BlindfoldRenderer::new), JJKItems.BLINDFOLD);

        event.registerFluidType(fluidRenderer(JJKFluidTypes.CHIMERA_SHADOW_GARDEN.get().getTintColor()), JJKFluidTypes.CHIMERA_SHADOW_GARDEN);
        event.registerFluidType(fluidRenderer(JJKFluidTypes.FAKE_WATER.get().getTintColor()), JJKFluidTypes.FAKE_WATER);
    }

    private static IClientItemExtensions itemRenderer(Supplier<? extends BlockEntityWithoutLevelRenderer> factory) {
        return new IClientItemExtensions() {
            private BlockEntityWithoutLevelRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) this.renderer = factory.get();
                return this.renderer;
            }
        };
    }

    private static class ArmorRendererExtension implements IClientItemExtensions {
        private final Supplier<? extends GeoArmorRenderer<?>> factory;
        @Nullable
        private final ResourceLocation itemModel;
        private GeoArmorRenderer<?> renderer;
        private BlockEntityWithoutLevelRenderer inventoryRenderer;

        private ArmorRendererExtension(Supplier<? extends GeoArmorRenderer<?>> factory) {
            this.factory = factory;
            this.itemModel = null;
        }

        private ArmorRendererExtension(Supplier<? extends GeoArmorRenderer<?>> factory, String itemModel) {
            this.factory = factory;
            this.itemModel = ResourceLocation.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "armor/" + itemModel);
        }

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (this.itemModel == null) return IClientItemExtensions.super.getCustomRenderer();
            if (this.inventoryRenderer == null) {
                this.inventoryRenderer = new GeoItemRenderer<>(new DefaultedItemGeoModel<>(this.itemModel));
            }
            return this.inventoryRenderer;
        }

        @Override
        public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
            if (this.renderer == null) this.renderer = this.factory.get();
            Minecraft minecraft = Minecraft.getInstance();
            this.renderer.prepForRender(entity, stack, slot, original, minecraft.renderBuffers().bufferSource(),
                    minecraft.getTimer().getGameTimeDeltaPartialTick(true), 0, 0, 0, 0);
            return this.renderer;
        }
    }

    private static final class GunExtension extends ArmorRendererExtension {
        private GunExtension() {
            super(GunRenderer::new, "gun");
        }

        @Override
        public HumanoidModel.@NotNull ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
            return JJKArmPoses.GUN.getValue();
        }

        @Override
        public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack itemInHand, float partialTick, float equipProcess, float swingProcess) {
            InteractionHand hand = arm == player.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            if (!player.getItemInHand(hand).isEmpty()) return false;

            poseStack.translate(0.7625F, -0.4F, 1.5F);
            poseStack.mulPose(Axis.YN.rotationDegrees(6.0F));
            poseStack.mulPose(Axis.XN.rotationDegrees(90.0F));
            poseStack.scale(2.5F, 2.5F, 2.5F);

            float f = Mth.sqrt(swingProcess);
            float f1 = Mth.sin(f * Mth.PI);
            float f2 = 0.4F * Mth.sin(f * (Mth.PI * 2.0F));
            float f3 = -0.3F * Mth.sin(swingProcess * Mth.PI);
            poseStack.translate(0.0F, f2 - 0.3F * f1, f3);

            return true;
        }
    }

    private static IClientFluidTypeExtensions fluidRenderer(int tintColor) {
        return new IClientFluidTypeExtensions() {
            private static final ResourceLocation UNDERWATER_LOCATION = ResourceLocation.parse("textures/misc/underwater.png"),
                    WATER_STILL = ResourceLocation.parse("block/water_still"),
                    WATER_FLOW = ResourceLocation.parse("block/water_flow"),
                    WATER_OVERLAY = ResourceLocation.parse("block/water_overlay");

            @Override
            public ResourceLocation getStillTexture() {
                return WATER_STILL;
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return WATER_FLOW;
            }

            @Override
            public @NotNull ResourceLocation getOverlayTexture() {
                return WATER_OVERLAY;
            }

            @Override
            public ResourceLocation getRenderOverlayTexture(Minecraft mc) {
                return UNDERWATER_LOCATION;
            }

            @Override
            public int getTintColor() {
                return tintColor;
            }

            @Override
            public @NotNull Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector3f fluidFogColor) {
                return Vec3.fromRGB24(tintColor).toVector3f();
            }

            @Override
            public void modifyFogRender(Camera camera, FogRenderer.FogMode mode, float renderDistance, float partialTick, float nearDistance, float farDistance, FogShape shape) {
                RenderSystem.setShaderFogStart(-8.0F);
                RenderSystem.setShaderFogEnd(96.0F);
                RenderSystem.setShaderFogShape(FogShape.CYLINDER);
            }
        };
    }
}
