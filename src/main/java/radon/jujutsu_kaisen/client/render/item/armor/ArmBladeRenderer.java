package radon.jujutsu_kaisen.client.render.item.armor;


import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.item.armor.ArmBladeItem;
import com.geckolib.model.DefaultedItemGeoModel;
import com.geckolib.renderer.GeoArmorRenderer;

public class ArmBladeRenderer extends GeoArmorRenderer<ArmBladeItem, HumanoidRenderState> {
    public ArmBladeRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "armor/arm_blade")));
    }
}