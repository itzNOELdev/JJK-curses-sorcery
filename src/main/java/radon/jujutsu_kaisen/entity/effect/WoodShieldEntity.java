package radon.jujutsu_kaisen.entity.effect;


import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.ability.registry.JJKAbilities;
import radon.jujutsu_kaisen.data.ability.IAbilityData;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;
import radon.jujutsu_kaisen.data.sorcerer.ISorcererData;
import radon.jujutsu_kaisen.entity.registry.JJKEntities;

import javax.annotation.Nullable;
import java.util.UUID;

public class WoodShieldEntity extends Mob {
    private static final float STRENGTH = 50.0F;

    @Nullable
    private Vec3 pos;

    @Nullable
    private UUID ownerUUID;
    @Nullable
    private LivingEntity cachedOwner;

    public WoodShieldEntity(EntityType<? extends Mob> pType, Level pLevel) {
        super(pType, pLevel);
    }

    public WoodShieldEntity(LivingEntity owner) {
        super(JJKEntities.WOOD_SHIELD.get(), owner.level());

        this.setOwner(owner);
        this.pos = owner.position();

        this.setPos(owner.position());

        IJujutsuCapability cap = owner.getCapability(JujutsuCapabilityHandler.INSTANCE);

        if (cap == null) return;

        ISorcererData data = cap.getSorcererData();

        AttributeInstance attribute = this.getAttribute(Attributes.MAX_HEALTH);

        if (attribute != null) {
            attribute.setBaseValue(STRENGTH * data.getAbilityOutput(JJKAbilities.WOOD_SHIELD.get()));
            this.setHealth(this.getMaxHealth());
        }
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();

        this.level().addFreshEntity(new WoodShieldSegmentEntity(this));
    }

    @Override
    public @NotNull Vec3 getDeltaMovement() {
        return Vec3.ZERO;
    }

    @Override
    public boolean isSilent() {
        return true;
    }

    @Override
    public @NotNull EntityDimensions getDefaultDimensions(@NotNull Pose pPose) {
        LivingEntity owner = this.getOwner();

        if (owner == null) {
            return super.getDimensions(pPose);
        }
        return EntityDimensions.fixed(owner.getBbWidth(), owner.getBbHeight()).scale(1.25F);
    }

    @Override
    public void tick() {
        this.refreshDimensions();

        LivingEntity owner = this.getOwner();

        if (!this.level().isClientSide() && owner != null) {
            IJujutsuCapability cap = owner.getCapability(JujutsuCapabilityHandler.INSTANCE);

            if (cap == null) return;

            IAbilityData data = cap.getAbilityData();

            if (!data.hasToggled(JJKAbilities.WOOD_SHIELD.get())) {
                this.discard();
                return;
            }
        }

        if (!this.level().isClientSide() && (owner == null || !owner.isAlive())) {
            this.discard();
        } else {
            super.tick();

            if (owner != null && this.pos != null) {
                owner.teleportTo(this.pos.x, this.pos.y, this.pos.z);
            }
        }
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public void aiStep() {
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected boolean updateFluidInteraction() {
        return false;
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
    public boolean isInWall() {
        return false;
    }

    @Override
    public boolean isPersistenceRequired() {
        return true;
    }

    @Override
    public void addAdditionalSaveData(@NotNull ValueOutput output) {
        super.addAdditionalSaveData(output);

        if (this.pos != null) {
            output.putDouble("pos_x", this.pos.x);
            output.putDouble("pos_y", this.pos.y);
            output.putDouble("pos_z", this.pos.z);
        }

        if (this.ownerUUID != null) {
            output.store("owner", UUIDUtil.CODEC, this.ownerUUID);
        }
    }

    @Override
    public void readAdditionalSaveData(@NotNull ValueInput input) {
        super.readAdditionalSaveData(input);

        this.pos = new Vec3(input.getDoubleOr("pos_x", 0.0D), input.getDoubleOr("pos_y", 0.0D), input.getDoubleOr("pos_z", 0.0D));

        input.read("owner", UUIDUtil.CODEC).ifPresent(id -> this.ownerUUID = id);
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
