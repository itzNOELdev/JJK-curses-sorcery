package radon.jujutsu_kaisen.client.render.item.armor;


import net.minecraft.resources.ResourceLocation;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.item.armor.GunItem;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class GunRenderer extends GeoArmorRenderer<GunItem> {
    public GunRenderer() {
        super(new DefaultedItemGeoModel<>(ResourceLocation.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "armor/gun")));
    }
}