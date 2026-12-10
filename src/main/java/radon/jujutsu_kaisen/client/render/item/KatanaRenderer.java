package radon.jujutsu_kaisen.client.render.item;


import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.item.cursed_tool.KatanaItem;
import com.geckolib.model.DefaultedItemGeoModel;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.base.GeoRenderState;

public class KatanaRenderer extends GeoItemRenderer<KatanaItem> {
    public KatanaRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "katana")));
    }

    @Override
    public Identifier getTextureLocation(GeoRenderState state) {
        return Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, String.format("textures/item/%s.png", BuiltInRegistries.ITEM.getKey(state.getGeckolibData(CURRENT_ITEM)).getPath()));
    }
}
