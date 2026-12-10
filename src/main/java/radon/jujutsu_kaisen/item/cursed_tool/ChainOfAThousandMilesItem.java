package radon.jujutsu_kaisen.item.cursed_tool;


import radon.jujutsu_kaisen.client.render.item.ChainOfAThousandMilesRenderer;
import radon.jujutsu_kaisen.client.JJKClientExtensions;
import java.util.function.Consumer;
import com.geckolib.animatable.client.GeoRenderProvider;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.data.sorcerer.SorcererGrade;
import radon.jujutsu_kaisen.entity.projectile.ThrownChainProjectile;
import radon.jujutsu_kaisen.item.CursedToolItem;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;


public class ChainOfAThousandMilesItem extends CursedToolItem implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public ChainOfAThousandMilesItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public int getUseDuration(@NotNull ItemStack pStack, @NotNull LivingEntity entity) {
        return 72000;
    }

    @Override
    public @NotNull InteractionResult use(@NotNull Level pLevel, Player pPlayer, @NotNull InteractionHand pUsedHand) {
        ItemStack stack = pPlayer.getItemInHand(pUsedHand);
        pPlayer.startUsingItem(pUsedHand);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUseTick(@NotNull Level pLevel, @NotNull LivingEntity pLivingEntity, @NotNull ItemStack pStack, int pRemainingUseDuration) {
        super.onUseTick(pLevel, pLivingEntity, pStack, pRemainingUseDuration);

        ItemStack stack = pLivingEntity.getOffhandItem();

        if (stack.is(ItemTags.SWORDS) || stack.isEmpty() && pRemainingUseDuration == this.getUseDuration(pStack, pLivingEntity)) {
            ThrownChainProjectile projectile = new ThrownChainProjectile(pLivingEntity, stack.copy());
            pLevel.addFreshEntity(projectile);

            if (!stack.isEmpty()) {
                if (!(pLivingEntity instanceof Player player && player.getAbilities().instabuild)) {
                    stack.hurtAndBreak(1, pLivingEntity, EquipmentSlot.OFFHAND);
                }
                stack.shrink(1);

                if (stack.isEmpty()) {
                    pLivingEntity.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                }
            }
        }
    }

    @Override
    public SorcererGrade getGrade() {
        return SorcererGrade.SPECIAL_GRADE;
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(JJKClientExtensions.itemRenderer(ChainOfAThousandMilesRenderer::new));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {

    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
