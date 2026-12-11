package radon.jujutsu_kaisen.entity.domain;

import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.VeilHandler;
import radon.jujutsu_kaisen.ability.DomainExpansion;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;
import radon.jujutsu_kaisen.data.sorcerer.ISorcererData;
import radon.jujutsu_kaisen.data.sorcerer.Trait;
import radon.jujutsu_kaisen.network.packet.s2c.SyncSorcererDataS2CPacket;
import radon.jujutsu_kaisen.util.RotationUtil;

public abstract class OpenDomainExpansionEntity extends DomainExpansionEntity {
    private static final EntityDataAccessor<Integer> DATA_DIAMETER = SynchedEntityData.defineId(OpenDomainExpansionEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_HEIGHT = SynchedEntityData.defineId(OpenDomainExpansionEntity.class, EntityDataSerializers.INT);

    private AABB cachedBounds;
    private double cachedX = Double.NaN;
    private double cachedY = Double.NaN;
    private double cachedZ = Double.NaN;
    private int cachedDiameter = -1;
    private int cachedHeight = -1;

    public OpenDomainExpansionEntity(EntityType<?> pType, Level pLevel) {
        super(pType, pLevel);
    }

    public OpenDomainExpansionEntity(EntityType<?> pType, LivingEntity owner, DomainExpansion ability, int width, int height) {
        super(pType, owner, ability);

        Vec3 pos = owner.position()
                .subtract(RotationUtil.getTargetAdjustedLookAngle(owner)
                        .multiply(this.getBbWidth() / 2.0F, 0.0D, this.getBbWidth() / 2.0F));
        this.snapTo(pos.x, pos.y, pos.z, RotationUtil.getTargetAdjustedYRot(owner), RotationUtil.getTargetAdjustedXRot(owner));

        this.entityData.set(DATA_DIAMETER, width);
        this.entityData.set(DATA_HEIGHT, height);
    }

    @Override
    public AABB getBounds() {
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        int diameter = this.getDiameter();
        int height = this.getHeight();
        if (this.cachedBounds == null || x != this.cachedX || y != this.cachedY || z != this.cachedZ
                || diameter != this.cachedDiameter || height != this.cachedHeight) {
            double radius = (double) diameter / 2;
            double halfH = (double) height / 2;
            this.cachedBounds = new AABB(x - radius, y - halfH, z - radius, x + radius, y + halfH, z + radius);
            this.cachedX = x;
            this.cachedY = y;
            this.cachedZ = z;
            this.cachedDiameter = diameter;
            this.cachedHeight = height;
        }
        return this.cachedBounds;
    }

    @Override
    public boolean isBarrier(BlockPos pos) {
        double dx = pos.getX() - this.getX();
        double dz = pos.getZ() - this.getZ();
        double dy = Math.abs(pos.getY() - this.getY());

        double radius = (double) this.getDiameter() / 2;
        double height = (double) this.getHeight() / 2;

        return dx * dx + dz * dz <= radius * radius && dy <= height;
    }
    @Override
    public boolean isInsideBarrier(BlockPos pos) {
        return this.isBarrier(pos);
    }

    @Override
    public boolean isBarrierOrInside(BlockPos pos) {
        return this.isBarrier(pos);
    }

    @Override
    public void push(@NotNull Entity pEntity) {

    }

    @Override
    public boolean canBeCollidedWith(@Nullable Entity other) {
        return true;
    }

    public int getDiameter() {
        return this.entityData.get(DATA_DIAMETER);
    }

    public int getHeight() {
        return this.entityData.get(DATA_HEIGHT);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder pBuilder) {
        super.defineSynchedData(pBuilder);

        pBuilder.define(DATA_DIAMETER, 0);
        pBuilder.define(DATA_HEIGHT, 0);
    }

    @Override
    public void addAdditionalSaveData(@NotNull ValueOutput output) {
        super.addAdditionalSaveData(output);

        output.putInt("diameter", this.getDiameter());
        output.putInt("height", this.getHeight());
    }

    @Override
    public void readAdditionalSaveData(@NotNull ValueInput input) {
        super.readAdditionalSaveData(input);

        this.entityData.set(DATA_DIAMETER, input.getIntOr("diameter", 0));
        this.entityData.set(DATA_HEIGHT, input.getIntOr("height", 0));
    }

    @Override
    public void performAttack() {
        LivingEntity owner = this.getOwner();

        if (owner == null) return;

        for (LivingEntity entity : this.getAffected()) {
            IJujutsuCapability cap = entity.getCapability(JujutsuCapabilityHandler.INSTANCE);

            if (cap != null) {
                ISorcererData data = cap.getSorcererData();

                if (data.hasTrait(Trait.HEAVENLY_RESTRICTION_BODY)) {
                    this.ability.onHitNonLiving(this, owner, entity.blockPosition(), true, this.instant);
                    continue;
                }
            }
            this.ability.onHitLiving(this, owner, entity, this.instant);
        }

        int interval = this.ability.getNonLivingBlockInterval(this, owner);
        if (interval <= 0 || !(this.level() instanceof ServerLevel serverLevel)) return;

        AABB bounds = this.getBounds();
        java.util.List<VeilHandler.BarrierSnapshot> intersecting = VeilHandler.getIntersectingSnapshots(serverLevel, bounds);
        boolean soleBarrier = intersecting.size() == 1 && intersecting.get(0).barrier() == this;

        double cx = this.getX();
        double cy = this.getY();
        double cz = this.getZ();
        double radius = (double) this.getDiameter() / 2;
        double halfH = (double) this.getHeight() / 2;
        double radiusSq = radius * radius;
        long time = this.getTime();

        int minX = Mth.floor(bounds.minX);
        int minY = Mth.floor(bounds.minY);
        int minZ = Mth.floor(bounds.minZ);
        int maxX = Mth.floor(bounds.maxX);
        int maxY = Mth.floor(bounds.maxY);
        int maxZ = Mth.floor(bounds.maxZ);

        BlockPos.MutableBlockPos mPos = new BlockPos.MutableBlockPos();
        for (int x = minX; x <= maxX; x++) {
            double dx = x - cx;
            double dxSq = dx * dx;
            if (dxSq > radiusSq) continue;
            for (int z = minZ; z <= maxZ; z++) {
                double dz = z - cz;
                if (dxSq + dz * dz > radiusSq) continue;
                for (int y = minY; y <= maxY; y++) {
                    if (Math.abs(y - cy) > halfH) continue;
                    mPos.set(x, y, z);
                    if ((time + mPos.asLong()) % interval != 0) continue;
                    if (!soleBarrier && VeilHandler.getOwner(intersecting, mPos) != this) continue;
                    this.ability.onHitNonLiving(this, owner, mPos.immutable(), false, this.instant);
                }
            }
        }
    }

    @Override
    public boolean canAttack() {
        return true;
    }

    @Override
    public void onRemovedFromLevel() {
        super.onRemovedFromLevel();

        if (this.level().isClientSide()) return;

        LivingEntity owner = this.getOwner();

        if (owner == null) return;

        IJujutsuCapability cap = owner.getCapability(JujutsuCapabilityHandler.INSTANCE);

        if (cap == null) return;

        ISorcererData data = cap.getSorcererData();

        data.setBurnout(DomainExpansion.BURNOUT);

        if (owner instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, new SyncSorcererDataS2CPacket(data.serializeNBT(player.registryAccess())));
        }
    }

    @Override
    public void tick() {
        super.tick();

        LivingEntity owner = this.getOwner();

        if (owner == null) return;

        if (this.level().isClientSide()) return;

        if (this.canAttack()) {
            this.performAttack();
        }
    }
}