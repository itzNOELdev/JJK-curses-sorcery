package radon.jujutsu_kaisen.entity.effect;


import radon.jujutsu_kaisen.entity.IUnculledEntity;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.ExplosionHandler;
import radon.jujutsu_kaisen.ability.registry.JJKAbilities;
import radon.jujutsu_kaisen.client.particle.ParticleColors;
import radon.jujutsu_kaisen.particle.TravelParticleOptions;
import radon.jujutsu_kaisen.damage.JJKDamageSources;
import radon.jujutsu_kaisen.entity.projectile.JujutsuProjectile;
import radon.jujutsu_kaisen.entity.registry.JJKEntities;
import radon.jujutsu_kaisen.util.EntityUtil;
import radon.jujutsu_kaisen.util.HelperMethods;
import radon.jujutsu_kaisen.util.RotationUtil;

import java.util.List;

public class MeteorEntity extends JujutsuProjectile implements IUnculledEntity {
    public static final int SIZE = 5;
    public static final int HEIGHT = 30;
    public static final int DELAY = 3 * 20;
    private static final EntityDataAccessor<Integer> DATA_EXPLOSION_TIME = SynchedEntityData.defineId(MeteorEntity.class, EntityDataSerializers.INT);
    private static final int MAX_SIZE = 15;
    private static final double SPEED = 3.0D;
    private static final int DURATION = 5 * 20;
    private static final float DAMAGE = 10.0F;

    private int cachedDimensionSize = -1;

    public MeteorEntity(EntityType<? extends Projectile> pType, Level pLevel) {
        super(pType, pLevel);

    }

    public MeteorEntity(LivingEntity owner, float power) {
        super(JJKEntities.METEOR.get(), owner.level(), owner, power);

        owner.setPos(owner.position().add(0.0D, MeteorEntity.HEIGHT + MeteorEntity.getSize(power), 0.0D));

        this.applyOffset();
    }

    public static int getSize(float power) {
        return Math.min(MAX_SIZE, Math.round(SIZE * power));
    }

    @Override
    public void push(@NotNull Entity pEntity) {

    }

    @Override
    public boolean canBeCollidedWith(@Nullable Entity other) {
        return true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder pBuilder) {
        super.defineSynchedData(pBuilder);

        pBuilder.define(DATA_EXPLOSION_TIME, 0);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double pDistance) {
        return true;
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    public @NotNull Vec3 getPassengerRidingPosition(@NotNull Entity pEntity) {
        return super.getPassengerRidingPosition(pEntity)
                .add(0.0D, this.getBbHeight() / 2, 0.0D);
    }

    @Override
    protected void readAdditionalSaveData(@NotNull ValueInput input) {
        super.readAdditionalSaveData(input);

        this.setExplosionTime(input.getIntOr("explosion_time", 0));
    }

    @Override
    protected void addAdditionalSaveData(@NotNull ValueOutput output) {
        super.addAdditionalSaveData(output);

        output.putInt("explosion_time", this.getExplosionTime());
    }

    private float getFrictionInfluencedSpeed(float pFriction) {
        return this.onGround() ? 0.7F * (0.21600002F / (pFriction * pFriction * pFriction)) : 0.02F;
    }

    public Vec3 handleRelativeFrictionAndCalculateMovement(Vec3 pDeltaMovement, float pFriction) {
        this.moveRelative(this.getFrictionInfluencedSpeed(pFriction), pDeltaMovement);
        this.move(MoverType.SELF, this.getDeltaMovement());
        return this.getDeltaMovement();
    }

    private void doPush(Entity entity) {
        entity.push(this);
    }

    private void pushEntities() {
        AABB bounds = AABB.ofSize(this.position(), this.getSize() * 2, this.getSize() * 2, this.getSize() * 2);

        if (this.level().isClientSide()) {
            this.level().getEntities(EntityTypeTest.forClass(Player.class), bounds, EntitySelector.pushableBy(this)).forEach(this::doPush);
        } else {
            List<Entity> entities = this.level().getEntities(this, bounds, EntitySelector.pushableBy(this));

            if (!entities.isEmpty()) {
                int i = ((ServerLevel) this.level()).getGameRules().get(GameRules.MAX_ENTITY_CRAMMING);

                if (i > 0 && entities.size() > i - 1 && this.random.nextInt(4) == 0) {
                    int j = 0;

                    for (Entity entity : entities) {
                        if (!entity.isPassenger()) {
                            ++j;
                        }
                    }

                    if (j > i - 1) {
                        EntityUtil.hurt(this, this.damageSources().cramming(), 6.0F);
                    }
                }

                for (Entity entity : entities) {
                    this.doPush(entity);
                }
            }
        }
    }

    @Override
    protected net.minecraft.world.entity.InterpolationHandler createInterpolationHandler() {
        return net.minecraft.world.entity.LinearInterpolationHandler.create(this);
    }

    public void travel() {
        if (this.isLocalInstanceAuthoritative()) {
            double d0 = 0.08D;

            BlockPos pos = this.getBlockPosBelowThatAffectsMyMovement();
            float f2 = this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getFriction(level(), this.getBlockPosBelowThatAffectsMyMovement(), this);
            float f3 = this.onGround() ? f2 * 0.91F : 0.91F;
            Vec3 vec35 = this.handleRelativeFrictionAndCalculateMovement(Vec3.ZERO, f2);

            double d2 = vec35.y;

            if (this.level().isClientSide() && !this.level().hasChunkAt(pos)) {
                if (this.getY() > (double) this.level().getMinY()) {
                    d2 = -0.1D;
                } else {
                    d2 = 0.0D;
                }
            } else if (!this.isNoGravity()) {
                d2 -= d0;
            }
            this.setDeltaMovement(vec35.x * (double) f3, d2 * (double) 0.98F, vec35.z * (double) f3);
        }
    }

    public void aiStep() {
        if (this.isLocalInstanceAuthoritative()) {
            this.getInterpolation().cancel();
            this.syncPacketPositionCodec(this.getX(), this.getY(), this.getZ());
        }

        if (!this.isInterpolating() && !this.isEffectiveAi()) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.98D));
        }

        Vec3 vec31 = this.getDeltaMovement();
        double d1 = vec31.x;
        double d3 = vec31.y;
        double d5 = vec31.z;

        if (Math.abs(vec31.x) < 0.003D) {
            d1 = 0.0D;
        }
        if (Math.abs(vec31.y) < 0.003D) {
            d3 = 0.0D;
        }
        if (Math.abs(vec31.z) < 0.003D) {
            d5 = 0.0D;
        }
        this.setDeltaMovement(d1, d3, d5);
        this.travel();
        this.pushEntities();
    }

    public int getSize() {
        return Math.round(getSize(this.getPower()) * ((float) Math.min(DELAY, this.getTime()) / DELAY));
    }

    @Override
    public @NotNull EntityDimensions getDimensions(@NotNull Pose pPose) {
        int size = this.getSize();
        return EntityDimensions.fixed(size, size);
    }

    private void hurtEntities() {
        double radius = this.getSize();
        AABB bounds = this.getBoundingBox().inflate(radius);

        if (this.getOwner() instanceof LivingEntity owner) {
            for (Entity entity : EntityUtil.getTouchableEntities(Entity.class, this.level(), owner, bounds)) {
                if (Math.sqrt(entity.distanceToSqr(this.getX(), this.getY() + (this.getBbHeight() / 2), this.getZ())) >= this.getSize())
                    continue;
                if (!EntityUtil.hurt(entity, JJKDamageSources.indirectJujutsuAttack(this, owner, JJKAbilities.MAXIMUM_METEOR.get()), DAMAGE * this.getPower()))
                    continue;
                entity.setRemainingFireTicks(10 * 20);
            }
        }
    }

    @Override
    protected boolean isProjectile() {
        return false;
    }

    private void spawnParticles() {
        Vec3 center = new Vec3(this.getX(), this.getY() + (this.getBbHeight() / 2), this.getZ());

        float radius = this.getSize() * 1.1F;
        int count = (int) (radius * Math.PI * 2) / 2;

        for (int i = 0; i < count; i++) {
            double theta = this.random.nextDouble() * Math.PI * 2;
            double phi = this.random.nextDouble() * Math.PI;

            double xOffset = radius * Math.sin(phi) * Math.cos(theta);
            double yOffset = radius * Math.sin(phi) * Math.sin(theta);
            double zOffset = radius * Math.cos(phi);

            double x = center.x + xOffset;
            double y = center.y + yOffset;
            double z = center.z + zOffset;

            this.level().addParticle(new TravelParticleOptions(center, ParticleColors.FIRE_ORANGE, radius * 0.4F, 0.25F, true, true, 20),
                    true, false, x, y, z, 0.0D, 0.0D, 0.0D);
        }
    }

    private void evaporateWater() {
        if (!(this.getOwner() instanceof LivingEntity owner)) return;
        if (!(this.level() instanceof ServerLevel serverLevel)) return;

        float radius = this.getSize();
        double radiusSq = radius * radius;
        AABB bounds = AABB.ofSize(this.position(), radius * 2, radius * 2, radius * 2);
        Vec3 center = bounds.getCenter();
        double cx = center.x;
        double cy = center.y;
        double cz = center.z;

        ServerExplosion explosion = new ServerExplosion(serverLevel, owner, null, null,
                center, this.getPower() * 20.0F, false, Explosion.BlockInteraction.DESTROY);
        BlockPos.MutableBlockPos mPos = new BlockPos.MutableBlockPos();

        for (int x = (int) bounds.minX; x <= bounds.maxX; x++) {
            double dx = x - cx;
            double dxSq = dx * dx;
            if (dxSq > radiusSq) continue;
            for (int y = (int) bounds.minY; y <= bounds.maxY; y++) {
                double dy = y - cy;
                double dxySq = dxSq + dy * dy;
                if (dxySq > radiusSq) continue;
                for (int z = (int) bounds.minZ; z <= bounds.maxZ; z++) {
                    double dz = z - cz;
                    if (dxySq + dz * dz > radiusSq) continue;

                    mPos.set(x, y, z);
                    BlockState state = serverLevel.getBlockState(mPos);
                    if (state.getFluidState().isEmpty()) continue;

                    if (!HelperMethods.isDestroyable(serverLevel, this, owner, mPos, explosion)) continue;

                    BlockPos pos = mPos.immutable();
                    serverLevel.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    serverLevel.levelEvent(LevelEvent.LAVA_FIZZ, pos, 0);
                }
            }
        }
    }

    private void breakBlocks() {
        if (!(this.getOwner() instanceof LivingEntity owner)) return;
        if (!(this.level() instanceof ServerLevel serverLevel)) return;

        float radius = this.getSize();
        double radiusSq = radius * radius;
        AABB bounds = AABB.ofSize(this.position().add(0.0D, this.getBbHeight() / 2, 0.0D), radius * 2, radius * 2, radius * 2);
        Vec3 center = bounds.getCenter();
        double centerX = center.x;
        double centerY = center.y;
        double centerZ = center.z;

        ServerExplosion explosion = new ServerExplosion(serverLevel, owner, null, null,
                center, this.getPower() * 20.0F, false, Explosion.BlockInteraction.DESTROY);
        BlockPos.MutableBlockPos mPos = new BlockPos.MutableBlockPos();

        for (int x = (int) bounds.minX; x <= bounds.maxX; x++) {
            double dx = x - centerX;
            double dxSq = dx * dx;
            if (dxSq > radiusSq) continue;
            for (int y = (int) bounds.minY; y <= bounds.maxY; y++) {
                double dy = y - centerY;
                double dxySq = dxSq + dy * dy;
                if (dxySq > radiusSq) continue;
                for (int z = (int) bounds.minZ; z <= bounds.maxZ; z++) {
                    double dz = z - centerZ;
                    if (dxySq + dz * dz > radiusSq) continue;

                    mPos.set(x, y, z);
                    BlockState state = serverLevel.getBlockState(mPos);
                    if (state.isAir() || !state.getFluidState().isEmpty()) continue;

                    if (!HelperMethods.isDestroyable(serverLevel, this, owner, mPos, explosion)) continue;

                    serverLevel.destroyBlock(mPos.immutable(), false);
                }
            }
        }
    }

    public int getExplosionTime() {
        return this.entityData.get(DATA_EXPLOSION_TIME);
    }

    private void setExplosionTime(int time) {
        this.entityData.set(DATA_EXPLOSION_TIME, time);
    }

    private void applyOffset() {
        Entity owner = this.getOwner();

        if (owner == null) return;

        Vec3 look = RotationUtil.getTargetAdjustedLookAngle(owner);
        this.setPos(owner.position().subtract(look.multiply(this.getBbWidth() * 2, this.getSize() * 2, this.getBbWidth() * 2)));
    }

    @Override
    public void tick() {
        super.tick();

        int currentSize = this.getSize();
        if (this.cachedDimensionSize != currentSize) {
            this.cachedDimensionSize = currentSize;
            this.refreshDimensions();
        }

        if (this.getExplosionTime() == 0 && this.getTime() - DELAY >= DURATION) {
            this.discard();
            return;
        }

        if (this.level().isClientSide()) {
            this.spawnParticles();
        }

        if (this.getOwner() instanceof LivingEntity owner) {
            if (this.getTime() >= DELAY && this.getExplosionTime() == 0) {
                this.move(MoverType.SELF, this.getDeltaMovement());
            } else {
                this.aiStep();
            }

            if (this.getTime() < DELAY) {
                Vec3 movement = owner.getDeltaMovement();

                if (movement.y < 0.0D) {
                    owner.setDeltaMovement(movement.x, 0.0D, movement.z);
                    owner.moveRelative(0.02F * 2, new Vec3(owner.xxa, 0.0D, owner.zza));
                }

                if (!this.level().isClientSide()) {
                    this.applyOffset();
                }
            } else if (!this.level().isClientSide()) {
                this.hurtEntities();

                if (this.getTime() == DELAY) {
                    this.setDeltaMovement(RotationUtil.getTargetAdjustedLookAngle(owner).scale(SPEED));
                }

                int duration = this.getSize() * 5;

                int time = this.getExplosionTime();

                if (time > 0) {
                    if (time >= duration) {
                        this.discard();
                    } else {
                        this.setExplosionTime(++time);
                    }
                } else {
                    Vec3 start = this.position();
                    Vec3 end = start.add(this.getDeltaMovement().scale((double) this.getSize() / 2));

                    BlockHitResult clip = this.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));

                    if (!this.level().getBlockState(clip.getBlockPos()).isAir()) {
                        this.setExplosionTime(1);

                        ExplosionHandler.spawn(this.level().dimension(), clip.getLocation(), this.getSize() * 1.5F, duration, this.getPower() * 0.5F, owner,
                                JJKDamageSources.indirectJujutsuAttack(this, owner, JJKAbilities.MAXIMUM_METEOR.get()), true);
                    }
                    this.breakBlocks();
                }
                this.evaporateWater();
            }
        }
    }
}
