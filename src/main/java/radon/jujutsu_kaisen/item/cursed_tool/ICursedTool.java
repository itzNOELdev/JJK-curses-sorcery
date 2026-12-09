package radon.jujutsu_kaisen.item.cursed_tool;


import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface ICursedTool {
    // JJKDamageEvent.Attack
    default boolean doPreHurtEffects(ItemStack stack, DamageSource source, LivingEntity attacker, LivingEntity victim, float amount) {
        return false;
    }

    // JJKDamageEvent.BeforeArmor
    default float doHurtEffects(ItemStack stack, DamageSource source, LivingEntity attacker, LivingEntity victim, float amount) {
        return amount;
    }

    // JJKDamageEvent.BeforeHealth
    default void doPostHurtEffects(ItemStack stack, DamageSource source, LivingEntity attacker, LivingEntity victim) {
    }
}
