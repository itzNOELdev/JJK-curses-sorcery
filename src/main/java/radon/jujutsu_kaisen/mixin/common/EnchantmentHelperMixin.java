package radon.jujutsu_kaisen.mixin.common;


import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import radon.jujutsu_kaisen.util.CuriosUtil;

@Mixin(EnchantmentHelper.class)
public class EnchantmentHelperMixin {
    @Inject(method = "getEnchantmentLevel(Lnet/minecraft/core/Holder;Lnet/minecraft/world/entity/LivingEntity;)I", at = @At("RETURN"), cancellable = true)
    private static void getEnchantmentLevel(Holder<Enchantment> pEnchantment, LivingEntity pEntity, CallbackInfoReturnable<Integer> cir) {
        int current = cir.getReturnValue();
        int updated = CuriosUtil.getMaxHandEnchantmentLevel(pEntity, pEnchantment, current);
        if (updated != current) {
            cir.setReturnValue(updated);
        }
    }
}
