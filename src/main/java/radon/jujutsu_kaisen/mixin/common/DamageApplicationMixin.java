package radon.jujutsu_kaisen.mixin.common;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;
import radon.jujutsu_kaisen.event.JJKDamageEvent;

@Mixin({LivingEntity.class, Player.class})
public abstract class DamageApplicationMixin {
    // Player overrides actuallyHurt, so both implementations need the post-absorption hook.
    @WrapOperation(method = "actuallyHurt", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/common/damagesource/DamageContainer;getNewDamage()F"),
            slice = @Slice(from = @At(value = "FIELD",
                    target = "Lnet/neoforged/neoforge/common/damagesource/DamageContainer$Reduction;ABSORPTION:Lnet/neoforged/neoforge/common/damagesource/DamageContainer$Reduction;")),
            require = 1, allow = 1)
    private float jujutsuKaisen$beforeHealth(DamageContainer container, Operation<Float> original) {
        float amount = original.call(container);
        JJKDamageEvent.BeforeHealth event = NeoForge.EVENT_BUS.post(
                new JJKDamageEvent.BeforeHealth((LivingEntity) (Object) this, container.getSource(), amount));
        float damage = event.isCanceled() ? 0.0F : event.getAmount();
        container.setNewDamage(damage);
        return damage;
    }
}
