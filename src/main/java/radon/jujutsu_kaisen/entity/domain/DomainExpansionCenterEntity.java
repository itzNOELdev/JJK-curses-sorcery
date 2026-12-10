package radon.jujutsu_kaisen.entity.domain;

import radon.jujutsu_kaisen.entity.JJKEntity;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import radon.jujutsu_kaisen.cursed_technique.CursedTechnique;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.entity.domain.DomainExpansionEntity;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;

import java.util.UUID;

public class DomainExpansionCenterEntity extends JJKEntity implements GeoEntity {
    private static final EntityDataAccessor<Integer> DATA_TIME = SynchedEntityData.defineId(DomainExpansionCenterEntity.class, EntityDataSerializers.INT);

    @Nullable
    private UUID domainUUID;
    @Nullable
    private DomainExpansionEntity cachedDomain;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public DomainExpansionCenterEntity(EntityType<?> pType, Level pLevel) {
        super(pType, pLevel);
    }

    public DomainExpansionCenterEntity(EntityType<?> pType, DomainExpansionEntity domain) {
        super(pType, domain.level());

        this.setDomain(domain);
    }

    @Override
    public void tick() {
        this.setTime(this.getTime() + 1);

        DomainExpansionEntity domain = this.getDomain();

        if (!this.level().isClientSide() && (domain == null || domain.isRemoved())) {
            this.discard();
        } else {
            super.tick();
        }
    }

    public void setDomain(@Nullable DomainExpansionEntity domain) {
        if (domain != null) {
            this.domainUUID = domain.getUUID();
            this.cachedDomain = domain;
        }
    }

    @Nullable
    public DomainExpansionEntity getDomain() {
        if (this.cachedDomain != null && !this.cachedDomain.isRemoved()) {
            return this.cachedDomain;
        } else if (this.domainUUID != null && this.level() instanceof ServerLevel) {
            this.cachedDomain = (DomainExpansionEntity) ((ServerLevel) this.level()).getEntity(this.domainUUID);
            return this.cachedDomain;
        } else {
            return null;
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder pBuilder) {
        pBuilder.define(DATA_TIME, 0);
    }

    public int getTime() {
        return this.entityData.get(DATA_TIME);
    }

    public void setTime(int time) {
        this.entityData.set(DATA_TIME, time);
    }

    @Override
    protected void addAdditionalSaveData(@NotNull ValueOutput output) {
        if (this.domainUUID != null) {
            output.store("domain", UUIDUtil.CODEC, this.domainUUID);
        }
        output.putInt("time", this.getTime());
    }

    @Override
    protected void readAdditionalSaveData(@NotNull ValueInput input) {
        input.read("domain", UUIDUtil.CODEC).ifPresent(id -> this.domainUUID = id);
        this.setTime(input.getIntOr("time", 0));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {

    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}