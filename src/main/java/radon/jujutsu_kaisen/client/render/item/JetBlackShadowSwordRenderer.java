package radon.jujutsu_kaisen.client.render.item;


import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.item.JetBlackShadowSwordItem;
import com.geckolib.model.DefaultedItemGeoModel;
import com.geckolib.renderer.GeoItemRenderer;

public class JetBlackShadowSwordRenderer extends GeoItemRenderer<JetBlackShadowSwordItem> {
    public JetBlackShadowSwordRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "jet_black_shadow_sword")));
    }
}