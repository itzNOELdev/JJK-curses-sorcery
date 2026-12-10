package radon.jujutsu_kaisen.client.render.item;


import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.item.cursed_tool.PlayfulCloudItem;
import com.geckolib.model.DefaultedItemGeoModel;
import com.geckolib.renderer.GeoItemRenderer;

public class PlayfulCloudRenderer extends GeoItemRenderer<PlayfulCloudItem> {
    public PlayfulCloudRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "playful_cloud")));
    }
}
