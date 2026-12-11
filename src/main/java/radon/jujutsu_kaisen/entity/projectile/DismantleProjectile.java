package radon.jujutsu_kaisen.entity.projectile;


import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import radon.jujutsu_kaisen.ability.registry.JJKAbilities;
import radon.jujutsu_kaisen.particle.SlicedEntityParticleOptions;
import radon.jujutsu_kaisen.config.ConfigHolder;
import radon.jujutsu_kaisen.damage.JJKDamageSources;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;
import radon.jujutsu_kaisen.data.sorcerer.ISorcererData;
import radon.jujutsu_kaisen.entity.domain.DomainExpansionEntity;
import radon.jujutsu_kaisen.entity.registry.JJKEntities;
import radon.jujutsu_kaisen.util.EntityUtil;
import radon.jujutsu_kaisen.util.HelperMethods;
import radon.jujutsu_kaisen.util.ParticleUtil;
import radon.jujutsu_kaisen.util.RotationUtil;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DismantleProjectile extends JujutsuProjectile {
    public static final int MIN_LENGTH = 4;
    public static final int MAX_LENGTH = 12;
    private static final EntityDataAccessor<Integer> DATA_DEATH = SynchedEntityData.defineId(DismantleProjectile.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_ROLL = SynchedEntityData.defineId(DismantleProjectile.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_LENGTH = SynchedEntityData.defineId(DismantleProjectile.class, EntityDataSerializers.INT);
    private boolean instant;
    private boolean destroy = true;
    private int destroyed;

    public DismantleProjectile(EntityType<? extends Projectile> pType, Level pLevel) {
        super(pType, pLevel);
    }

    public DismantleProjectile(LivingEntity owner, float power, float roll) {
        this(JJKEntities.DISMANTLE.get(), owner, power, roll);
    }

    public DismantleProjectile(EntityType<? extends Projectile> pType, LivingEntity owner, float power, float roll) {
        super(pType, owner.level(), owner, power);

        Vec3 look = RotationUtil.getTargetAdjustedLookAngle(owner);
        EntityUtil.offset(this, look, new Vec3(owner.getX(), owner.getEyeY() - (this.getBbHeight() / 2), owner.getZ()).add(look));

        this.setRoll(roll);
    }

    public DismantleProjectile(LivingEntity owner, float power, float roll, Vec3 pos, int length) {
        this(owner, power, roll, pos, length, true);
    }

    public DismantleProjectile(LivingEntity owner, float power, float roll, Vec3 pos, int length, boolean destroy) {
        super(JJKEntities.DISMANTLE.get(), owner.level(), owner, power);

        Vec3 look = RotationUtil.getTargetAdjustedLookAngle(owner);
        EntityUtil.offset(this, look, pos.subtract(0.0D, this.getBbHeight() / 2, 0.0D));

        this.setRoll(roll);
        this.setLength(length);

        this.destroy = destroy;
    }

    public DismantleProjectile(LivingEntity owner, float power, float roll, Vec3 pos, int length, boolean destroy, boolean instant) {
        this(owner, power, roll, pos, length, destroy);

        this.snapTo(pos.x, pos.y, pos.z, (this.random.nextFloat() - 0.5F) * 360.0F, 0.0F);

        this.instant = instant;
    }

    protected boolean isInfinite() {
        return false;
    }

    protected float getDamage() {
        return 10.0F;
    }

    public int getMinLength() {
        return MIN_LENGTH;
    }

    public int getMaxLength() {
        return MAX_LENGTH;
    }

    public int getScalar() {
        return 4;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder pBuilder) {
        super.defineSynchedData(pBuilder);

        pBuilder.define(DATA_DEATH, 0);
        pBuilder.define(DATA_ROLL, 0.0F);
        pBuilder.define(DATA_LENGTH, 0);
    }

    public boolean isDying() {
        return this.getDeath() > 0;
    }

    public int getDeath() {
        return this.entityData.get(DATA_DEATH);
    }

    public void setDeath(int death) {
        this.entityData.set(DATA_DEATH, death);
    }

    public int getLength() {
        int length = this.entityData.get(DATA_LENGTH);
        return length > 0 ? length : Math.max(this.getMinLength(), Math.min(this.getMaxLength(), Mth.floor(this.getScalar() * this.getPower())));
    }

    private void setLength(int length) {
        this.entityData.set(DATA_LENGTH, length);
    }

    public float getRoll() {
        return this.entityData.get(DATA_ROLL);
    }

    private void setRoll(float roll) {
        this.entityData.set(DATA_ROLL, roll);
    }

    @Override
    protected void addAdditionalSaveData(@NotNull ValueOutput output) {
        super.addAdditionalSaveData(output);

        output.putInt("death", this.getDeath());
        output.putFloat("roll", this.getRoll());
        output.putInt("length", this.getLength());
        output.putBoolean("instant", this.instant);
        output.putBoolean("destroy", this.destroy);
        output.putInt("destroyed", this.destroyed);
    }

    @Override
    protected void readAdditionalSaveData(@NotNull ValueInput input) {
        super.readAdditionalSaveData(input);

        this.entityData.set(DATA_DEATH, input.getIntOr("death", 0));
        this.entityData.set(DATA_ROLL, input.getFloatOr("roll", 0.0F));
        this.entityData.set(DATA_LENGTH, input.getIntOr("length", 0));
        this.instant = input.getBooleanOr("instant", false);
        this.destroy = input.getBooleanOr("destroy", false);
        this.destroyed = input.getIntOr("destroyed", 0);
    }

    @Override
    protected void onHitBlock(@NotNull BlockHitResult pResult) {
        super.onHitBlock(pResult);

        if (pResult.isInside()) {
            this.setDeltaMovement(Vec3.ZERO);
        }
    }

    public Set<Entity> getHits() {
        if (!(this.getOwner() instanceof LivingEntity owner)) return Set.of();

        Vec3 center = this.position().add(0.0D, this.getBbHeight() / 2, 0.0D);

        float yaw = this.getYRot();
        float pitch = this.getXRot();
        float roll = this.getRoll();

        Vec3 forward = this.calculateViewVector(pitch, yaw);
        Vec3 up = this.calculateViewVector(pitch - 90.0F, yaw);

        Quaternionf quaternion = new Quaternionf().rotateAxis((float) Math.toRadians(-roll), (float) forward.x, (float) forward.y, (float) forward.z);
        Vec3 side = new Vec3(quaternion.transform(forward.cross(up).toVector3f()));

        int length = this.getLength();
        Vec3 start = center.add(side.scale((double) length / 2));
        Vec3 end = center.add(forward.subtract(side.scale((double) length / 2)));

        Set<Entity> hits = new HashSet<>();

        double depth = Math.max(1, Math.round(this.getDeltaMovement().length()));

        // Only living entities are acted on in tick(); querying every entity made each slash scan all other slashes nearby.
        List<LivingEntity> entities = EntityUtil.getTouchableEntities(LivingEntity.class, this.level(), owner, AABB.ofSize(center, 16.0D, 16.0D, 16.0D));
        ServerExplosion explosion = null;

        for (int z = 0; z < depth; z++) {
            for (int x = 0; x < length; x++) {
                BlockPos current = BlockPos.containing(start.add(end.subtract(start).scale((1.0D / length) * x).add(forward.scale(z))));

                AABB bounds = AABB.ofSize(Vec3.atCenterOf(current), 0.5D, 0.5D, 0.5D);

                for (LivingEntity entity : entities) {
                    if (entity.getBoundingBox().intersects(bounds)) {
                        hits.add(entity);
                    }
                }

                if (!this.destroy) continue;

                if (explosion == null) {
                    explosion = new ServerExplosion((ServerLevel) this.level(), owner, null, null, center,
                            this.getPower() * 20.0F, false, Explosion.BlockInteraction.DESTROY);
                }

                if (!HelperMethods.isDestroyable((ServerLevel) this.level(), this, owner, current, explosion)) continue;

                BlockState state = this.level().getBlockState(current);

                boolean destroyed;

                if (state.getFluidState().isEmpty()) {
                    destroyed = owner.level().setBlock(current, Blocks.AIR.defaultBlockState(),
                            Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                } else {
                    destroyed = this.level().setBlockAndUpdate(current, Blocks.AIR.defaultBlockState());
                }

                if (destroyed) {
                    this.destroyed++;
                }
            }
        }
        return hits;
    }

    @Override
    public void tick() {
        if (this.isDying()) {
            int death = this.getDeath();

            if (--death == 0) {
                this.discard();
                return;
            }
            this.setDeath(death);
        }

        if (!this.level().isClientSide() && !this.isDying()) {
            for (Entity entity : this.getHits()) {
                if (!(entity instanceof LivingEntity living)) continue;
                if (!(this.getOwner() instanceof LivingEntity owner)) continue;

                if (living == owner) continue;

                IJujutsuCapability cap = owner.getCapability(JujutsuCapabilityHandler.INSTANCE);

                if (cap == null) continue;

                ISorcererData data = cap.getSorcererData();

                DomainExpansionEntity domain = data.getSummonByClass(DomainExpansionEntity.class);
                EntityUtil.hurt(living, JJKDamageSources.indirectJujutsuAttack(domain == null ? this : domain, owner, JJKAbilities.DISMANTLE.get()),
                        this.getDamage() * this.getPower());

                if (!living.isDeadOrDying()) {
                    this.setDeath(5);
                    continue;
                }

                if (!ConfigHolder.SERVER.entitySlicing.get()) continue;

                Vec3 center = this.position().add(0.0D, this.getBbHeight() / 2.0F, 0.0D);

                float yaw = this.getYRot();
                float pitch = this.getXRot();
                float roll = this.getRoll();

                Vec3 forward = this.calculateViewVector(pitch, yaw);
                Vec3 up = this.calculateViewVector(pitch - 90.0F, yaw);

                Quaternionf quaternion = new Quaternionf().rotateAxis((float) Math.toRadians(-roll), (float) forward.x, (float) forward.y, (float) forward.z);
                Vec3 side = new Vec3(quaternion.transform(forward.cross(up).toVector3f()));

                int length = this.getLength();
                Vec3 start = side.scale((double) length / 2);
                Vec3 end = forward.subtract(start);

                Vec3 plane = end.cross(start).normalize();

                float distance = (float) plane.dot(center.subtract(living.position()));

                ParticleUtil.sendParticles((ServerLevel) this.level(), new SlicedEntityParticleOptions(living.getId(), plane.toVector3f(), distance),
                        true, living.getX(), living.getY(), living.getZ(), 0.0D, 0.0D, 0.0D);

                living.setInvisible(true);
            }

            if (this.instant || this.getDeltaMovement().lengthSqr() <= 1.0E-7D ||
                    (!this.isInfinite() && this.destroyed >= this.getLength() * 2)) {
                this.setDeath(this.isDomain() ? 1 : 5);
                this.setDeltaMovement(Vec3.ZERO);
            }
        }

        super.tick();
    }
}
