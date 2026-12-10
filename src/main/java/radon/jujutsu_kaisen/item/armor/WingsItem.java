package radon.jujutsu_kaisen.item.armor;


import radon.jujutsu_kaisen.client.render.item.armor.WingsRenderer;
import radon.jujutsu_kaisen.client.JJKClientExtensions;
import java.util.function.Consumer;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.*;
import com.geckolib.constant.dataticket.DataTicket;
import com.google.common.reflect.TypeToken;
import com.geckolib.util.GeckoLibUtil;


public class WingsItem extends Item implements GeoItem {
    public static final DataTicket<RawAnimation> FLIGHT_ANIMATION = DataTicket.create("jjk_wings_flight", new TypeToken<>() {});

    private static final RawAnimation FLY_VERTICAL = RawAnimation.begin().thenLoop("move.fly_vertical");
    private static final RawAnimation FLY_HORIZONTAL = RawAnimation.begin().thenLoop("move.fly_horizontal");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public WingsItem(Properties pProperties) {
        super(pProperties);
    }

    public static RawAnimation flightAnimation(LivingEntity entity) {
        if (entity.onGround()) return null;
        return new Vec3(entity.xxa, 0.0D, entity.zza).lengthSqr() > 1.0E-7D ? FLY_HORIZONTAL : FLY_VERTICAL;
    }

    private PlayState flyPredicate(AnimationTest<WingsItem> animationState) {
        RawAnimation animation = animationState.getData(FLIGHT_ANIMATION);
        return animation == null ? PlayState.STOP : animationState.setAndContinue(animation);
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(JJKClientExtensions.armorRenderer(WingsRenderer::new, "wings"));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController<>("Default", 20, this::flyPredicate));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}