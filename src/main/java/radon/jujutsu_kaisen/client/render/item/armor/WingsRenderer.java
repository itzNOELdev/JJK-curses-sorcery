package radon.jujutsu_kaisen.client.render.item.armor;


import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.item.armor.WingsItem;
import com.geckolib.model.DefaultedItemGeoModel;
import com.geckolib.renderer.GeoArmorRenderer;

public class WingsRenderer extends GeoArmorRenderer<WingsItem, HumanoidRenderState> {
    public WingsRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "armor/wings")));
    }

    @Override
    public void addRenderData(WingsItem item, RenderData data, HumanoidRenderState state, float partialTick) {
        var animation = WingsItem.flightAnimation(data.entity());
        if (animation != null) {
            state.addGeckolibData(WingsItem.FLIGHT_ANIMATION, animation);
        }
    }
}
