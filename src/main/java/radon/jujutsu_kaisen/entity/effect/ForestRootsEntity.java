package radon.jujutsu_kaisen.entity.effect;


import radon.jujutsu_kaisen.entity.IUnculledEntity;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.entity.projectile.JujutsuProjectile;
import radon.jujutsu_kaisen.entity.registry.JJKEntities;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;

import java.util.UUID;

public class ForestRootsEntity extends JujutsuProjectile implements GeoEntity, IUnculledEntity {
    private static final int DURATION = 5 * 20;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    @Nullable
    private UUID victimUUID;
    @Nullable
    private Entity cachedVictim;

    private Vec3 pos;

    public ForestRootsEntity(EntityType<? extends Projectile> pType, Level pLevel) {
        super(pType, pLevel);

    }

    public ForestRootsEntity(LivingEntity owner, float power, Entity target) {
        this(JJKEntities.FOREST_ROOTS.get(), target.level());

        this.setOwner(owner);
        this.setPower(power);

        this.setVictim(target);

        this.pos = target.position();

        this.snapTo(target.getX(), target.getY(), target.getZ(), target.getYRot(), 0.0F);
    }

    @Override
    protected boolean isProjectile() {
        return false;
    }

    @Override
    public void tick() {
        Entity victim = this.getVictim();

        if (!this.level().isClientSide() && (victim == null || victim.isRemoved() || !victim.isAlive())) {
            this.discard();
        } else {
            super.tick();

            if (this.getTime() >= DURATION) {
                this.discard();
            } else if (victim != null) {
                if (this.pos != null) {
                    victim.teleportTo(this.pos.x, this.pos.y, this.pos.z);
                }
            }
        }
    }

    @Nullable
    public Entity getVictim() {
        if (this.cachedVictim != null && !this.cachedVictim.isRemoved()) {
            return this.cachedVictim;
        } else if (this.victimUUID != null && this.level() instanceof ServerLevel) {
            this.cachedVictim = ((ServerLevel) this.level()).getEntity(this.victimUUID);
            return this.cachedVictim;
        } else {
            return null;
        }
    }

    public void setVictim(@Nullable Entity victim) {
        if (victim != null) {
            this.victimUUID = victim.getUUID();
            this.cachedVictim = victim;
        }
    }

    @Override
    public void addAdditionalSaveData(@NotNull ValueOutput output) {
        output.putDouble("pos_x", this.pos.x);
        output.putDouble("pos_y", this.pos.y);
        output.putDouble("pos_z", this.pos.z);

        if (this.victimUUID != null) {
            output.store("victim", UUIDUtil.CODEC, this.victimUUID);
        }
    }

    @Override
    public void readAdditionalSaveData(@NotNull ValueInput input) {
        this.pos = new Vec3(input.getDoubleOr("pos_x", 0.0D), input.getDoubleOr("pos_y", 0.0D), input.getDoubleOr("pos_z", 0.0D));

        input.read("victim", UUIDUtil.CODEC).ifPresent(id -> this.victimUUID = id);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {

    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}