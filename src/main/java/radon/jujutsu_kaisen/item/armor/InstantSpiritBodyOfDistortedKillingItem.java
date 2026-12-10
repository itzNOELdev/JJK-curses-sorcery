package radon.jujutsu_kaisen.item.armor;


import radon.jujutsu_kaisen.client.render.item.armor.InstantSpiritBodyOfDistortedKillingRenderer;
import radon.jujutsu_kaisen.client.JJKClientExtensions;
import java.util.function.Consumer;
import com.geckolib.animatable.client.GeoRenderProvider;
import net.minecraft.world.item.Item;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;


public class InstantSpiritBodyOfDistortedKillingItem extends Item implements GeoItem {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("misc.idle");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public InstantSpiritBodyOfDistortedKillingItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(JJKClientExtensions.armorRenderer(InstantSpiritBodyOfDistortedKillingRenderer::new, "instant_spirit_body_of_distorted_killing"));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController<>("Default", 20, state -> state.setAndContinue(IDLE)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}