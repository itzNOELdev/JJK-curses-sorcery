package radon.jujutsu_kaisen.client.render.item;


import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.item.cursed_tool.KamutokeDaggerItem;
import com.geckolib.model.DefaultedItemGeoModel;
import com.geckolib.renderer.GeoItemRenderer;

public class KamutokeDaggerRenderer extends GeoItemRenderer<KamutokeDaggerItem> {
    public KamutokeDaggerRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "kamutoke_dagger")));
    }
}
