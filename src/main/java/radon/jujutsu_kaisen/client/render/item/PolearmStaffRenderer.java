package radon.jujutsu_kaisen.client.render.item;


import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.item.cursed_tool.PolearmStaffItem;
import com.geckolib.model.DefaultedItemGeoModel;
import com.geckolib.renderer.GeoItemRenderer;

public class PolearmStaffRenderer extends GeoItemRenderer<PolearmStaffItem> {
    public PolearmStaffRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "polearm_staff")));
    }
}