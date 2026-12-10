package radon.jujutsu_kaisen.client;

import org.joml.Vector4f;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.client.renderer.fog.FogData;
import com.geckolib.animatable.client.GeoRenderProvider;
import net.minecraft.util.ARGB;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSources;
import radon.jujutsu_kaisen.block.fluid.JJKFluids;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.block.fluid.JJKFluidTypes;
import radon.jujutsu_kaisen.item.registry.JJKItems;
import com.geckolib.model.DefaultedItemGeoModel;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.GeoItemRenderer;

import java.util.function.Supplier;

@EventBusSubscriber(modid = JujutsuKaisen.MOD_ID, value = Dist.CLIENT)
public final class JJKClientExtensions {
    private JJKClientExtensions() {
    }

    @SubscribeEvent
    public static void register(RegisterClientExtensionsEvent event) {
        event.registerItem(new GunExtension(), JJKItems.GUN);

        event.registerFluidType(fluidRenderer(JJKFluidTypes.CHIMERA_SHADOW_GARDEN.get().getTintColor()), JJKFluidTypes.CHIMERA_SHADOW_GARDEN);
        event.registerFluidType(fluidRenderer(JJKFluidTypes.FAKE_WATER.get().getTintColor()), JJKFluidTypes.FAKE_WATER);
    }

    public static GeoRenderProvider itemRenderer(Supplier<? extends GeoItemRenderer<?>> factory) {
        return new GeoRenderProvider() {
            private GeoItemRenderer<?> renderer;

            @Override
            public GeoItemRenderer<?> getGeoItemRenderer() {
                if (this.renderer == null) this.renderer = factory.get();
                return this.renderer;
            }
        };
    }

    public static GeoRenderProvider armorRenderer(Supplier<? extends GeoArmorRenderer<?, ?>> factory) {
        return armorRenderer(factory, null);
    }

    public static GeoRenderProvider armorRenderer(Supplier<? extends GeoArmorRenderer<?, ?>> factory,
                                                  @Nullable String itemModel) {
        return new GeoRenderProvider() {
            private GeoArmorRenderer<?, ?> armor;
            private GeoItemRenderer<?> item;

            @Override
            public GeoArmorRenderer<?, ?> getGeoArmorRenderer(ItemStack stack, EquipmentSlot slot) {
                if (this.armor == null) this.armor = factory.get();
                return this.armor;
            }

            @Override
            public @Nullable GeoItemRenderer<?> getGeoItemRenderer() {
                if (this.item == null && itemModel != null) {
                    Identifier id = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "armor/" + itemModel);
                    this.item = new GeoItemRenderer<>(new DefaultedItemGeoModel<>(id));
                }
                return this.item;
            }
        };
    }

    private static final class GunExtension implements IClientItemExtensions {
        @Override
        public HumanoidModel.@NotNull ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
            return JJKArmPoses.GUN.getValue();
        }

        @Override
        public boolean applyForgeHandTransform(PoseStack poseStack, PlayerRenderState player, HumanoidArm arm, ItemStack itemInHand, float partialTick, float equipProcess, float swingProcess) {
            if (player.avatarRenderState == null) return false;
            ItemStack held = arm == player.avatarRenderState.mainArm
                    ? player.firstPersonHandsAndItems.mainHandItem : player.firstPersonHandsAndItems.offHandItem;
            if (!held.isEmpty()) return false;

            poseStack.translate(0.7625F, -0.4F, 1.5F);
            poseStack.rotate(Axis.YN.rotationDegrees(6.0F));
            poseStack.rotate(Axis.XN.rotationDegrees(90.0F));
            poseStack.scale(2.5F, 2.5F, 2.5F);

            float f = Mth.sqrt(swingProcess);
            float f1 = Mth.sin(f * Mth.PI);
            float f2 = 0.4F * Mth.sin(f * (Mth.PI * 2.0F));
            float f3 = -0.3F * Mth.sin(swingProcess * Mth.PI);
            poseStack.translate(0.0F, f2 - 0.3F * f1, f3);

            return true;
        }
    }

    @SubscribeEvent
    public static void registerFluidModels(RegisterFluidModelsEvent event) {
        event.register(waterModel(JJKFluidTypes.CHIMERA_SHADOW_GARDEN.get().getTintColor()),
                JJKFluids.CHIMERA_SHADOW_GARDEN_SOURCE, JJKFluids.CHIMERA_SHADOW_GARDEN_FLOWING);
        event.register(waterModel(JJKFluidTypes.FAKE_WATER.get().getTintColor()),
                JJKFluids.FAKE_WATER_SOURCE, JJKFluids.FAKE_WATER_FLOWING);
    }

    private static FluidModel.Unbaked waterModel(int tintColor) {
        return new FluidModel.Unbaked(
                new Material(Identifier.withDefaultNamespace("block/water_still"), true),
                new Material(Identifier.withDefaultNamespace("block/water_flow"), true),
                new Material(Identifier.withDefaultNamespace("block/water_overlay"), true),
                FluidTintSources.constant(tintColor | 0xFF000000));
    }

    private static IClientFluidTypeExtensions fluidRenderer(int tintColor) {
        return new IClientFluidTypeExtensions() {
            private static final Identifier UNDERWATER_LOCATION = Identifier.withDefaultNamespace("textures/misc/underwater.png");

            @Override
            public Identifier getRenderOverlayTexture(Minecraft mc) {
                return UNDERWATER_LOCATION;
            }

            @Override
            public void modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f fluidFogColor) {
                fluidFogColor.set(ARGB.vector3fFromRGB24(tintColor), fluidFogColor.w());
            }

            @Override
            public void modifyFogRender(Camera camera, @Nullable FogEnvironment environment, float renderDistance, float partialTick, FogData fogData) {
                fogData.environmentalStart = -8.0F;
                fogData.environmentalEnd = 96.0F;
            }
        };
    }
}
