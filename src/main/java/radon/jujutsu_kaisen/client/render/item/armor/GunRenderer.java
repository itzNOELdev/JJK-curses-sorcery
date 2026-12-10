package radon.jujutsu_kaisen.client.render.item.armor;


import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.item.armor.GunItem;
import com.geckolib.model.DefaultedItemGeoModel;
import com.geckolib.renderer.GeoArmorRenderer;

public class GunRenderer extends GeoArmorRenderer<GunItem, HumanoidRenderState> {
    public GunRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "armor/gun")));
    }
}