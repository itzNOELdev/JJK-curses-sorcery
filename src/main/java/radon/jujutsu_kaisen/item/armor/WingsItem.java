package radon.jujutsu_kaisen.item.armor;


import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.util.GeckoLibUtil;


public class WingsItem extends ArmorItem implements GeoItem {
    private static final RawAnimation FLY_VERTICAL = RawAnimation.begin().thenLoop("move.fly_vertical");
    private static final RawAnimation FLY_HORIZONTAL = RawAnimation.begin().thenLoop("move.fly_horizontal");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public WingsItem(Holder<ArmorMaterial> pMaterial, Type pType, Properties pProperties) {
        super(pMaterial, pType, pProperties);
    }

    private PlayState flyPredicate(AnimationState<WingsItem> animationState) {
        if (animationState.getData(DataTickets.ENTITY) instanceof LivingEntity entity && !entity.onGround()) {
            return animationState.setAndContinue(new Vec3(entity.xxa, 0.0D, entity.zza).lengthSqr() > 1.0E-7D ? FLY_HORIZONTAL : FLY_VERTICAL);
        }
        return PlayState.STOP;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController<>(this, 20, this::flyPredicate));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}