package radon.jujutsu_kaisen.item.cursed_tool;


import radon.jujutsu_kaisen.client.render.item.KatanaRenderer;
import radon.jujutsu_kaisen.client.JJKClientExtensions;
import java.util.function.Consumer;
import com.geckolib.animatable.client.GeoRenderProvider;
import net.minecraft.world.item.Item;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;


public class KatanaItem extends Item implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public KatanaItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(JJKClientExtensions.itemRenderer(KatanaRenderer::new));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {

    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
