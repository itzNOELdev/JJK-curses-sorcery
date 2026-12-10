package radon.jujutsu_kaisen.entity.ten_shadows;


import radon.jujutsu_kaisen.entity.JJKEntity;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.ability.registry.JJKAbilities;
import radon.jujutsu_kaisen.data.ability.IAbilityData;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;
import radon.jujutsu_kaisen.entity.registry.JJKEntities;
import radon.jujutsu_kaisen.sound.JJKSounds;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.*;
import com.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.UUID;

public class WheelEntity extends JJKEntity implements GeoEntity {
    private static final EntityDataAccessor<Integer> DATA_SPIN = SynchedEntityData.defineId(WheelEntity.class, EntityDataSerializers.INT);

    private static final RawAnimation SPIN = RawAnimation.begin().thenPlay("misc.spin");

    private static final int SPIN_DURATION = 20;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    @Nullable
    private UUID ownerUUID;
    @Nullable
    private LivingEntity cachedOwner;

    public WheelEntity(EntityType<?> pType, Level pLevel) {
        super(pType, pLevel);
    }

    public WheelEntity(LivingEntity owner) {
        this(JJKEntities.WHEEL.get(), owner.level());

        this.setOwner(owner);

        this.setPos(owner.position());

        this.startRiding(owner);
    }

    public int getSpin() {
        return this.entityData.get(DATA_SPIN);
    }

    public void setSpin(int spin) {
        this.entityData.set(DATA_SPIN, spin);
    }

    @Override
    public @NotNull Vec3 getVehicleAttachmentPoint(@NotNull Entity pEntity) {
        return super.getVehicleAttachmentPoint(pEntity)
                .add(0.0D, 0.1F, 0.0D);
    }

    public void spin() {
        this.setSpin(SPIN_DURATION);
        this.playSound(JJKSounds.WHEEL.get(), 3.0F, 1.0F);
    }

    @Nullable
    public LivingEntity getOwner() {
        if (this.cachedOwner != null && !this.cachedOwner.isRemoved()) {
            return this.cachedOwner;
        } else if (this.ownerUUID != null && this.level() instanceof ServerLevel) {
            this.cachedOwner = (LivingEntity) ((ServerLevel) this.level()).getEntity(this.ownerUUID);
            return this.cachedOwner;
        } else {
            return null;
        }
    }

    public void setOwner(@Nullable LivingEntity pOwner) {
        if (pOwner != null) {
            this.ownerUUID = pOwner.getUUID();
            this.cachedOwner = pOwner;
        }
    }

    @Override
    public void tick() {
        LivingEntity owner = this.getOwner();

        if (!this.level().isClientSide() && owner != null) {
            IJujutsuCapability cap = owner.getCapability(JujutsuCapabilityHandler.INSTANCE);

            if (cap == null) return;

            IAbilityData data = cap.getAbilityData();

            if (!data.hasToggled(JJKAbilities.WHEEL.get())) {
                this.discard();
                return;
            }
        }

        if (!this.level().isClientSide() && (owner == null || !owner.isAlive() || !this.isPassenger())) {
            this.discard();
        } else {
            super.tick();

            if (!this.level().isClientSide()) {
                int spin = this.getSpin();

                if (spin > 0) {
                    this.setSpin(--spin);
                }
            }
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder pBuilder) {
        pBuilder.define(DATA_SPIN, 0);
    }

    @Override
    protected void readAdditionalSaveData(@NotNull ValueInput input) {
        input.read("owner", UUIDUtil.CODEC).ifPresent(id -> this.ownerUUID = id);
        this.setSpin(input.getIntOr("spin", 0));
    }

    @Override
    protected void addAdditionalSaveData(@NotNull ValueOutput output) {
        if (this.ownerUUID != null) {
            output.store("owner", UUIDUtil.CODEC, this.ownerUUID);
        }
        output.putInt("spin", this.getSpin());
    }

    @Override
    public void remove(@NotNull RemovalReason pReason) {
        super.remove(pReason);

        LivingEntity owner = this.getOwner();

        if (owner == null) return;

        IJujutsuCapability cap = owner.getCapability(JujutsuCapabilityHandler.INSTANCE);

        if (cap == null) return;

        IAbilityData data = cap.getAbilityData();

        if (data.hasToggled(JJKAbilities.WHEEL.get())) {
            data.toggle(JJKAbilities.WHEEL.get());
        }
    }

    private PlayState spinPredicate(AnimationTest<WheelEntity> animationState) {
        int spin = this.getSpin();

        if (spin > 0) {
            return animationState.setAndContinue(SPIN);
        }
        return PlayState.STOP;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController<>("Spin", this::spinPredicate));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public @NotNull Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity tracker) {
        Entity entity = this.getOwner();
        return new ClientboundAddEntityPacket(this, tracker, entity == null ? 0 : entity.getId());
    }

    @Override
    public void recreateFromPacket(@NotNull ClientboundAddEntityPacket pPacket) {
        super.recreateFromPacket(pPacket);

        LivingEntity owner = (LivingEntity) this.level().getEntity(pPacket.getData());

        if (owner != null) {
            this.setOwner(owner);
        }
    }
}
