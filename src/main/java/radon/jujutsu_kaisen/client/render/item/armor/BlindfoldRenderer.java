package radon.jujutsu_kaisen.client.render.item.armor;


import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.item.armor.BlindfoldItem;
import com.geckolib.model.DefaultedItemGeoModel;
import com.geckolib.renderer.GeoArmorRenderer;

public class BlindfoldRenderer extends GeoArmorRenderer<BlindfoldItem, HumanoidRenderState> {
    public BlindfoldRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "armor/blindfold")));
    }
}