package radon.jujutsu_kaisen.client.render.item.armor;


import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.item.armor.InstantSpiritBodyOfDistortedKillingItem;
import com.geckolib.model.DefaultedItemGeoModel;
import com.geckolib.renderer.GeoArmorRenderer;

public class InstantSpiritBodyOfDistortedKillingRenderer extends GeoArmorRenderer<InstantSpiritBodyOfDistortedKillingItem, HumanoidRenderState> {
    public InstantSpiritBodyOfDistortedKillingRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "armor/instant_spirit_body_of_distorted_killing")));
    }
}