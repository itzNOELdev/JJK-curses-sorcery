package radon.jujutsu_kaisen.client.render.item.armor;

import com.geckolib.model.DefaultedItemGeoModel;
import com.geckolib.renderer.GeoArmorRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.event.TransformationHandler;
import radon.jujutsu_kaisen.item.armor.InventoryCurseItem;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class InventoryCurseRenderer extends GeoArmorRenderer<InventoryCurseItem, HumanoidRenderState> implements ICurioRenderer {
    public InventoryCurseRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "armor/inventory_curse")));
    }

    @Override
    public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
            ItemStack stack, SlotContext slot, PoseStack poses, SubmitNodeCollector collector, int light,
            S state, RenderLayerParent<S, M> parent, EntityRendererProvider.Context context, float yRot, float xRot) {
        if (!(state instanceof HumanoidRenderState humanoid) || state.isInvisibleToPlayer
                || !(parent.getModel() instanceof HumanoidModel<?> model)) return;
        HumanoidRenderState armorState = TransformationHandler.copyArmorPose(humanoid, light);
        this.fillRenderState((InventoryCurseItem) stack.getItem(),
                new RenderData(stack, EquipmentSlot.CHEST, slot.entity(), model), armorState, humanoid.partialTick);
        this.performRenderPass(armorState, poses, collector, TransformationHandler.cameraState(), null);
    }
}
