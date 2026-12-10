package radon.jujutsu_kaisen.client.render.item;


import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.item.cursed_tool.HitenStaffItem;
import com.geckolib.model.DefaultedItemGeoModel;
import com.geckolib.renderer.GeoItemRenderer;

public class HitenStaffRenderer extends GeoItemRenderer<HitenStaffItem> {
    public HitenStaffRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "hiten_staff")));
    }
}
