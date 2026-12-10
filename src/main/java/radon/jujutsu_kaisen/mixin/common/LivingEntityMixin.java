package radon.jujutsu_kaisen.mixin.common;


import net.neoforged.neoforge.fluids.FluidType;
import net.minecraft.server.level.ServerLevel;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import radon.jujutsu_kaisen.ability.Ability;
import radon.jujutsu_kaisen.ability.IFlight;
import radon.jujutsu_kaisen.ability.registry.JJKAbilities;
import radon.jujutsu_kaisen.client.visual.ClientVisualHandler;
import radon.jujutsu_kaisen.data.ability.IAbilityData;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;
import radon.jujutsu_kaisen.effect.registry.JJKEffects;
import radon.jujutsu_kaisen.event.JJKDamageEvent;

import java.util.Stack;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Shadow
    protected Stack<DamageContainer> damageContainers;

    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void jujutsuKaisen$onAttack(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (NeoForge.EVENT_BUS.post(new JJKDamageEvent.Attack(entity, source, amount)).isCanceled()) {
            cir.setReturnValue(false);
        }
    }

    // LivingDamageEvent.Pre fires after armor. JJK's outgoing multipliers and energy
    // shields apply after blocking and the hurt cooldown, before armor takes damage.
    @WrapOperation(method = "hurtServer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;actuallyHurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)V"),
            require = 2, allow = 2)
    private void jujutsuKaisen$beforeArmor(LivingEntity entity, ServerLevel level, DamageSource source, float amount, Operation<Void> original) {
        DamageContainer container = this.damageContainers.peek();
        JJKDamageEvent.BeforeArmor event = NeoForge.EVENT_BUS.post(
                new JJKDamageEvent.BeforeArmor(entity, source, container.getNewDamage()));
        float damage = event.isCanceled() ? 0.0F : Math.max(0.0F, event.getAmount());
        container.setNewDamage(damage);
        if (damage > 0.0F) {
            original.call(entity, level, source, damage);
        }
    }

    @Shadow
    public abstract boolean hasEffect(Holder<MobEffect> pEffect);

    @Inject(method = "isFallFlying", at = @At("HEAD"), cancellable = true)
    public void isFallFlying(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;

        if (entity.level().isClientSide()) {
            ClientVisualHandler.ClientData client = ClientVisualHandler.get((LivingEntity) (Object) this);

            if (client == null) return;

            for (Ability ability : client.toggled) {
                if (!(ability instanceof IFlight flight)) continue;
                if (!flight.canFly(entity)) continue;
                cir.setReturnValue(true);
            }

            if (!(client.channeled instanceof IFlight flight)) return;

            if (!flight.canFly(entity)) return;

            cir.setReturnValue(true);
        } else {
            IJujutsuCapability cap = entity.getCapability(JujutsuCapabilityHandler.INSTANCE);

            if (cap == null) return;

            IAbilityData data = cap.getAbilityData();

            for (Ability ability : data.getToggled()) {
                if (!(ability instanceof IFlight flight)) continue;
                if (!flight.canFly(entity)) continue;
                cir.setReturnValue(true);
            }

            Ability channeled = data.getChanneled();

            if (!(channeled instanceof IFlight flight)) return;

            if (!flight.canFly(entity)) return;

            cir.setReturnValue(true);
        }
    }

    @Redirect(method = "travelInAir", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFriction(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)F"))
    public float travel(BlockState instance, LevelReader levelReader, BlockPos blockPos, Entity entity) {
        IJujutsuCapability cap = entity.getCapability(JujutsuCapabilityHandler.INSTANCE);

        if (cap != null) {
            IAbilityData data = cap.getAbilityData();

            if (data.hasToggled(JJKAbilities.DISMANTLE_SKATING.get()) && instance.getFluidState().isEmpty()) {
                return 1.0989F - 0.02F;
            }
        }
        return instance.getFriction(levelReader, blockPos, entity);
    }

    @Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;travel(Lnet/minecraft/world/phys/Vec3;)V"))
    public void travel(LivingEntity instance, Vec3 f4) {
        if (this.hasEffect(JJKEffects.STUN)) {
            instance.travel(Vec3.ZERO);
            return;
        }
        instance.travel(f4);
    }

    @Inject(method = "jumpFromGround", at = @At("HEAD"), cancellable = true)
    public void jumpFromGround(CallbackInfo ci) {
        if (this.hasEffect(JJKEffects.STUN)) ci.cancel();
    }

    @Inject(method = "jumpInFluid", at = @At("HEAD"), cancellable = true)
    public void jumpInFluid(FluidType type, CallbackInfo ci) {
        if (this.hasEffect(JJKEffects.STUN)) ci.cancel();
    }
}
