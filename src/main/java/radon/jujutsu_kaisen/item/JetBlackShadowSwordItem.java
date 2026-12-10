package radon.jujutsu_kaisen.item;


import radon.jujutsu_kaisen.client.render.item.JetBlackShadowSwordRenderer;
import radon.jujutsu_kaisen.client.JJKClientExtensions;
import java.util.function.Consumer;
import com.geckolib.animatable.client.GeoRenderProvider;
import radon.jujutsu_kaisen.data.sorcerer.SorcererGrade;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;


public class JetBlackShadowSwordItem extends CursedToolItem implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public JetBlackShadowSwordItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public SorcererGrade getGrade() {
        return SorcererGrade.GRADE_3;
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(JJKClientExtensions.itemRenderer(JetBlackShadowSwordRenderer::new));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {

    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
