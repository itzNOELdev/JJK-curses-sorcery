package radon.jujutsu_kaisen.client.render.item;


import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.item.cursed_tool.ChainOfAThousandMilesItem;
import com.geckolib.model.DefaultedItemGeoModel;
import com.geckolib.renderer.GeoItemRenderer;

public class ChainOfAThousandMilesRenderer extends GeoItemRenderer<ChainOfAThousandMilesItem> {
    public ChainOfAThousandMilesRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "chain_of_a_thousand_miles")));
    }
}
