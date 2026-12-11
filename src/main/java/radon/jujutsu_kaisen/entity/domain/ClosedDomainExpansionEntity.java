package radon.jujutsu_kaisen.entity.domain;


import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.VeilHandler;
import radon.jujutsu_kaisen.ability.DomainExpansion;
import radon.jujutsu_kaisen.ability.IClosedDomain;
import radon.jujutsu_kaisen.ability.registry.JJKAbilities;
import radon.jujutsu_kaisen.block.JJKBlocks;
import radon.jujutsu_kaisen.block.base.DomainTeardownScheduler;
import radon.jujutsu_kaisen.block.base.ITemporaryBlockEntity;
import radon.jujutsu_kaisen.block.base.TemporaryBlockEntity;
import radon.jujutsu_kaisen.block.entity.DomainBlockEntity;
import radon.jujutsu_kaisen.block.entity.DomainSkyBlockEntity;
import radon.jujutsu_kaisen.config.ConfigHolder;
import radon.jujutsu_kaisen.data.ability.IAbilityData;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;
import radon.jujutsu_kaisen.data.sorcerer.ISorcererData;
import radon.jujutsu_kaisen.data.sorcerer.Trait;
import radon.jujutsu_kaisen.entity.IDomain;
import radon.jujutsu_kaisen.entity.registry.JJKEntities;
import radon.jujutsu_kaisen.network.packet.s2c.SyncSorcererDataS2CPacket;
import radon.jujutsu_kaisen.util.HelperMethods;
import radon.jujutsu_kaisen.util.RotationUtil;

import java.util.*;

public class ClosedDomainExpansionEntity extends DomainExpansionEntity {
    private static final EntityDataAccessor<Integer> DATA_RADIUS = SynchedEntityData.defineId(ClosedDomainExpansionEntity.class, EntityDataSerializers.INT);

    private final Map<UUID, Vec3> positions = new HashMap<>();
    private final LongArrayList placedPositions = new LongArrayList();
    private final LongArrayList placedAirPositions = new LongArrayList();
    private final Long2ObjectOpenHashMap<BlockState> airStates = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectOpenHashMap<CompoundTag> airSavedNbt = new Long2ObjectOpenHashMap<>();
    @javax.annotation.Nullable
    private Int2ObjectOpenHashMap<LongArrayList> pendingBuild;
    private int buildCenterX;
    private int buildCenterY;
    private int buildCenterZ;
    private int buildStart;

    public ClosedDomainExpansionEntity(EntityType<?> pType, Level pLevel) {
        super(pType, pLevel);
    }

    public ClosedDomainExpansionEntity(LivingEntity owner, DomainExpansion ability) {
        this(JJKEntities.CLOSED_DOMAIN_EXPANSION.get(), owner, ability);
    }

    public ClosedDomainExpansionEntity(EntityType<?> pType, LivingEntity owner, DomainExpansion ability) {
        super(pType, owner, ability);

        int radius = ConfigHolder.SERVER.domainRadius.getAsInt();

        float yaw = RotationUtil.getTargetAdjustedYRot(owner);
        Vec3 direction = RotationUtil.calculateViewVector(0.0F, yaw);
        Vec3 behind = owner.position().subtract(0.0D, radius, 0.0D).add(direction.scale(radius - OFFSET));
        this.snapTo(behind.x, behind.y, behind.z, RotationUtil.getTargetAdjustedYRot(owner), RotationUtil.getTargetAdjustedXRot(owner));

        this.entityData.set(DATA_RADIUS, radius);
    }

    private boolean isCompleted() {
        int radius = this.getRadius();
        return this.getTime() >= radius * 2;
    }

    @Override
    public boolean isReadyToCollapse() {
        return this.isCompleted();
    }

    @Override
    public AABB getBounds() {
        return this.getBoundingBox();
    }

    @Override
    public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> pKey) {
        super.onSyncedDataUpdated(pKey);
        if (DATA_RADIUS.equals(pKey)) {
            this.refreshDimensions();
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder pBuilder) {
        super.defineSynchedData(pBuilder);

        pBuilder.define(DATA_RADIUS, 0);
    }

    @Override
    public void readAdditionalSaveData(@NotNull ValueInput input) {
        super.readAdditionalSaveData(input);

        this.entityData.set(DATA_RADIUS, input.getIntOr("radius", 0));

        for (Tag tag : input.read("positions", ExtraCodecs.NBT).flatMap(Tag::asList).orElseGet(ListTag::new)) {
            CompoundTag nbt = (CompoundTag) tag;
            this.positions.put(nbt.read("identifier", UUIDUtil.CODEC).orElseThrow(), new Vec3(nbt.getDoubleOr("x", 0.0D),
                    nbt.getDoubleOr("y", 0.0D), nbt.getDoubleOr("z", 0.0D)));
        }

        input.read("air_backup", ExtraCodecs.NBT).flatMap(Tag::asCompound).ifPresent(backup -> {
            long[] airPos = backup.getLongArray("air_pos").orElseGet(() -> new long[0]);
            for (long p : airPos) {
                this.placedAirPositions.add(p);
            }
            ListTag paletteTag = backup.getListOrEmpty("palette");
            List<BlockState> palette = new ArrayList<>(paletteTag.size());
            var blockLookup = this.level().holderLookup(Registries.BLOCK);
            for (Tag t : paletteTag) {
                palette.add(NbtUtils.readBlockState(blockLookup, (CompoundTag) t));
            }
            long[] statePos = backup.getLongArray("state_pos").orElseGet(() -> new long[0]);
            int[] stateIdx = backup.getIntArray("state_idx").orElseGet(() -> new int[0]);
            for (int i = 0; i < Math.min(statePos.length, stateIdx.length); i++) {
                int idx = stateIdx[i];
                if (idx >= 0 && idx < palette.size()) {
                    this.airStates.put(statePos[i], palette.get(idx));
                }
            }
            for (Tag t : backup.getListOrEmpty("saved")) {
                CompoundTag entry = (CompoundTag) t;
                long p = entry.getLongOr("pos", 0L);
                entry.getCompound("data").ifPresent(c -> this.airSavedNbt.put(p, c));
            }
        });
    }

    @Override
    public void addAdditionalSaveData(@NotNull ValueOutput output) {
        super.addAdditionalSaveData(output);

        output.putInt("radius", this.getRadius());

        ListTag positionsTag = new ListTag();

        for (Map.Entry<UUID, Vec3> entry : this.positions.entrySet()) {
            CompoundTag nbt = new CompoundTag();
            nbt.store("identifier", UUIDUtil.CODEC, entry.getKey());

            Vec3 position = entry.getValue();
            nbt.putDouble("x", position.x);
            nbt.putDouble("y", position.y);
            nbt.putDouble("z", position.z);

            positionsTag.add(nbt);
        }
        output.store("positions", ExtraCodecs.NBT, positionsTag);

        if (!this.placedAirPositions.isEmpty()) {
            CompoundTag backup = new CompoundTag();
            backup.putLongArray("air_pos", this.placedAirPositions.toLongArray());

            if (!this.airStates.isEmpty()) {
                Map<BlockState, Integer> paletteIndex = new HashMap<>();
                ListTag paletteTag = new ListTag();
                long[] statePos = new long[this.airStates.size()];
                int[] stateIdx = new int[this.airStates.size()];
                int i = 0;
                for (var entry : this.airStates.long2ObjectEntrySet()) {
                    BlockState s = entry.getValue();
                    int idx = paletteIndex.computeIfAbsent(s, k -> {
                        int next = paletteTag.size();
                        paletteTag.add(NbtUtils.writeBlockState(k));
                        return next;
                    });
                    statePos[i] = entry.getLongKey();
                    stateIdx[i] = idx;
                    i++;
                }
                backup.put("palette", paletteTag);
                backup.putLongArray("state_pos", statePos);
                backup.putIntArray("state_idx", stateIdx);
            }

            if (!this.airSavedNbt.isEmpty()) {
                ListTag savedList = new ListTag();
                for (var entry : this.airSavedNbt.long2ObjectEntrySet()) {
                    CompoundTag item = new CompoundTag();
                    item.putLong("pos", entry.getLongKey());
                    item.put("data", entry.getValue());
                    savedList.add(item);
                }
                backup.put("saved", savedList);
            }

            output.store("air_backup", ExtraCodecs.NBT, backup);
        }
    }

    public int getRadius() {
        return this.entityData.get(DATA_RADIUS);
    }

    @Override
    public boolean isBarrier(BlockPos pos) {
        int radius = this.getRadius();
        int dx = pos.getX() - Mth.floor(this.getX());
        int dy = pos.getY() - Mth.floor(this.getY() + radius);
        int dz = pos.getZ() - Mth.floor(this.getZ());
        long distSq = (long) dx * dx + (long) dy * dy + (long) dz * dz;
        long maxSq = (long) radius * radius;
        if (radius <= 2) return distSq <= maxSq;
        long inner = radius - 2L;
        return distSq >= inner * inner && distSq <= maxSq;
    }

    @Override
    public boolean isInsideBarrier(BlockPos pos) {
        int radius = this.getRadius();
        if (radius <= 2) return false;
        int dx = pos.getX() - Mth.floor(this.getX());
        int dy = pos.getY() - Mth.floor(this.getY() + radius);
        int dz = pos.getZ() - Mth.floor(this.getZ());
        long distSq = (long) dx * dx + (long) dy * dy + (long) dz * dz;
        long inner = radius - 2L;
        return distSq < inner * inner;
    }

    @Override
    public boolean isBarrierOrInside(BlockPos pos) {
        return this.isBarrier(pos) || this.isInsideBarrier(pos);
    }

    protected void createBlock(int delay, BlockPos pos, int radius, double distance) {
        if (distance > radius) return;

        if (!this.level().isInWorldBounds(pos)) return;

        BlockState previous = this.level().getBlockState(pos);

        if (previous.is(Blocks.BEDROCK)) return;

        if (this.isRemoved()) return;

        if (this.isOwnedByNonDomain(pos)) return;

        BlockEntity existing = this.level().getBlockEntity(pos);

        CompoundTag saved = null;

        if (existing != null && !(existing instanceof ITemporaryBlockEntity)) {
            saved = existing.saveWithFullMetadata(this.registryAccess());
        }

        boolean alreadyOwned = existing instanceof DomainBlockEntity dbe && this.uuid.equals(dbe.getIdentifier());

        int centerY = Mth.floor(this.getY() + radius);

        IClosedDomain closed = ((IClosedDomain) this.ability);

        List<Block> blocks = closed.getBlocks();

        Block block;

        if (distance >= radius - 1) block = JJKBlocks.DOMAIN.get();
        else if (distance >= radius - 2) block = JJKBlocks.DOMAIN_SKY.get();
        else if (pos.getY() < centerY) block = blocks.get(HelperMethods.RANDOM.nextInt(blocks.size()));
        else block = JJKBlocks.DOMAIN_AIR.get();

        if (block == JJKBlocks.DOMAIN_AIR.get()) {
            if (existing instanceof ITemporaryBlockEntity tmp) {
                previous = tmp.getOriginal();
                saved = tmp.getSaved();
            }

            boolean wasDomainAir = previous != null && previous.is(JJKBlocks.DOMAIN_AIR.get());
            if (TemporaryBlockEntity.replacePreservingInventory(this.level(), pos, block.defaultBlockState(),
                    Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE, existing) && !wasDomainAir) {
                long posLong = pos.asLong();
                this.placedAirPositions.add(posLong);
                if (previous != null && !previous.isAir()) {
                    this.airStates.put(posLong, previous);
                }
                if (saved != null) {
                    this.airSavedNbt.put(posLong, saved);
                }
            }
            return;
        }

        if (TemporaryBlockEntity.replacePreservingInventory(this.level(), pos, block.defaultBlockState(),
                Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE, existing) && !alreadyOwned) {
            this.placedPositions.add(pos.asLong());
        }

        if (existing instanceof ITemporaryBlockEntity tmp) {
            previous = tmp.getOriginal();
            saved = tmp.getSaved();
        }

        if (this.level().getBlockEntity(pos) instanceof DomainBlockEntity be) {
            be.create(this.uuid, delay, previous, saved);
            if (be instanceof DomainSkyBlockEntity sky && sky.getDomain() == null && this.ability != null) {
                Identifier abilityKey = JJKAbilities.getKey(this.ability);
                if (abilityKey != null) {
                    sky.setDomain(abilityKey);
                }
            }
        }
    }

    private void createBarrier(boolean instant, @Nullable AABB region) {
        LivingEntity owner = this.getOwner();

        if (owner == null) return;

        int radius = this.getRadius();

        this.buildCenterX = Mth.floor(this.getX());
        this.buildCenterY = Mth.floor(this.getY() + radius);
        this.buildCenterZ = Mth.floor(this.getZ());

        Vec3 direction = this.getLookAngle();
        Vec3 behind = this.position().subtract(direction.scale(radius - OFFSET)).add(0.0D, radius, 0.0D);

        if (instant) {
            this.pendingBuild = null;
        } else {
            this.pendingBuild = new Int2ObjectOpenHashMap<>(radius * 2 + 1);
            this.buildStart = this.getTime();
        }

        int rSq = radius * radius;
        BlockPos.MutableBlockPos mPos = new BlockPos.MutableBlockPos();

        for (int x = -radius; x <= radius; x++) {
            int x2 = x * x;
            if (x2 > rSq) continue;
            for (int y = -radius; y <= radius; y++) {
                int xy2 = x2 + y * y;
                if (xy2 > rSq) continue;
                for (int z = -radius; z <= radius; z++) {
                    int distSq = xy2 + z * z;
                    if (distSq > rSq) continue;

                    double distance = Math.sqrt(distSq);
                    int px = this.buildCenterX + x;
                    int py = this.buildCenterY + y;
                    int pz = this.buildCenterZ + z;

                    if (region != null && !region.contains(px + 0.5D, py + 0.5D, pz + 0.5D)) continue;

                    mPos.set(px, py, pz);

                    double bx = (px + 0.5D) - behind.x;
                    double by = (py + 0.5D) - behind.y;
                    double bz = (pz + 0.5D) - behind.z;
                    int delay = (int) Math.round(Math.sqrt(bx * bx + by * by + bz * bz)) / 2;

                    if (instant || delay == 0) {
                        this.createBlock(radius - delay, mPos.immutable(), radius, distance);
                    } else {
                        this.pendingBuild.computeIfAbsent(delay, ignored -> new LongArrayList()).add(mPos.asLong());
                    }
                }
            }
        }
    }

    @Override
    public @NotNull EntityDimensions getDimensions(@NotNull Pose pPose) {
        int physicalDiameter = this.getRadius() * 2;
        return EntityDimensions.fixed(physicalDiameter, physicalDiameter);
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
        if (interval <= 0) return;

        int radius = this.getRadius();
        int rSq = radius <= 1 ? 0 : (radius - 1) * (radius - 1);
        int cx = Mth.floor(this.getX());
        int cy = Mth.floor(this.getY() + radius);
        int cz = Mth.floor(this.getZ());
        long time = this.getTime();
        BlockPos.MutableBlockPos mPos = new BlockPos.MutableBlockPos();

        for (int x = -radius; x <= radius; x++) {
            int x2 = x * x;
            if (x2 >= rSq) continue;
            for (int y = -radius; y <= radius; y++) {
                int xy2 = x2 + y * y;
                if (xy2 >= rSq) continue;
                for (int z = -radius; z <= radius; z++) {
                    if (xy2 + z * z >= rSq) continue;
                    mPos.set(cx + x, cy + y, cz + z);
                    if ((time + mPos.asLong()) % interval != 0) continue;
                    this.ability.onHitNonLiving(this, owner, mPos.immutable(), false, this.instant);
                }
            }
        }
    }

    @Override
    public boolean canAttack() {
        if (!this.isCompleted()) return false;

        Set<IDomain> domains = VeilHandler.getDomains((ServerLevel) this.level(), this.getBounds());

        for (IDomain domain : domains) {
            if (domain == this) continue;

            if (this.shouldCollapse(domain.getStrength())) {
                this.discard();
            }
            return false;
        }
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
    public void onAddedToLevel() {
        super.onAddedToLevel();

        this.refreshDimensions();
    }

    private void check() {
        int radius = this.getRadius();

        BlockPos center = BlockPos.containing(this.position().add(0.0D, radius, 0.0D));

        Map<Direction, Integer> counts = new EnumMap<>(Direction.class);
        Map<Direction, Integer> totals = new EnumMap<>(Direction.class);

        for (Direction direction : Direction.values()) {
            counts.put(direction, 0);
            totals.put(direction, 0);
        }

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    double distance = Math.sqrt(x * x + y * y + z * z);

                    if (distance < radius - 2 || distance > radius) continue;

                    BlockPos pos = center.offset(x, y, z);

                    boolean intact = this.level().getBlockEntity(pos) instanceof DomainBlockEntity;

                    if (y > 0) {
                        totals.merge(Direction.UP, 1, Integer::sum);

                        if (intact) counts.merge(Direction.UP, 1, Integer::sum);
                    }
                    if (y < 0) {
                        totals.merge(Direction.DOWN, 1, Integer::sum);

                        if (intact) counts.merge(Direction.DOWN, 1, Integer::sum);
                    }
                    if (z > 0) {
                        totals.merge(Direction.SOUTH, 1, Integer::sum);

                        if (intact) counts.merge(Direction.SOUTH, 1, Integer::sum);
                    }
                    if (z < 0) {
                        totals.merge(Direction.NORTH, 1, Integer::sum);

                        if (intact) counts.merge(Direction.NORTH, 1, Integer::sum);
                    }
                    if (x > 0) {
                        totals.merge(Direction.EAST, 1, Integer::sum);

                        if (intact) counts.merge(Direction.EAST, 1, Integer::sum);
                    }
                    if (x < 0) {
                        totals.merge(Direction.WEST, 1, Integer::sum);

                        if (intact) counts.merge(Direction.WEST, 1, Integer::sum);
                    }
                }
            }
        }

        for (Direction direction : Direction.values()) {
            int total = totals.get(direction);

            if (total == 0) continue;

            if (counts.get(direction) / (float) total < 0.75F) {
                this.discard();
                return;
            }
        }
    }

    @Override
    public void remove(@NotNull RemovalReason pReason) {
        super.remove(pReason);

        this.pendingBuild = null;

        if (this.level() instanceof ServerLevel serverLevel) {
            if (this.placedPositions.isEmpty()) {
                int radius = this.getRadius();
                int cx = Mth.floor(this.getX());
                int cy = Mth.floor(this.getY() + radius);
                int cz = Mth.floor(this.getZ());
                int rSq = radius * radius;
                BlockPos.MutableBlockPos mPos = new BlockPos.MutableBlockPos();
                LongArrayList fallback = new LongArrayList();
                for (int x = -radius; x <= radius; x++) {
                    int x2 = x * x;
                    if (x2 > rSq) continue;
                    for (int y = -radius; y <= radius; y++) {
                        int xy2 = x2 + y * y;
                        if (xy2 > rSq) continue;
                        for (int z = -radius; z <= radius; z++) {
                            if (xy2 + z * z > rSq) continue;
                            mPos.set(cx + x, cy + y, cz + z);
                            if (serverLevel.isLoaded(mPos) && serverLevel.getBlockEntity(mPos) instanceof DomainBlockEntity be
                                    && this.uuid.equals(be.getIdentifier())) {
                                fallback.add(mPos.asLong());
                            }
                        }
                    }
                }
                DomainTeardownScheduler.enqueueDomain(serverLevel, this.uuid, fallback, this.placedAirPositions, this.airStates, this.airSavedNbt);
            } else {
                DomainTeardownScheduler.enqueueDomain(serverLevel, this.uuid, this.placedPositions, this.placedAirPositions, this.airStates, this.airSavedNbt);
            }

            Set<IDomain> domains = VeilHandler.getDomains(serverLevel, this.getBounds());

            for (IDomain domain : domains) {
                if (domain == this || !(domain instanceof ClosedDomainExpansionEntity closed)) continue;

                // Re-place the survivor's blocks over several ticks instead of rebuilding its whole sphere in this tick
                // (a ~2 s server freeze at radius 32). Only the overlap needs it, unless the survivor is still building.
                closed.createBarrier(false, closed.pendingBuild == null ? this.getBounds() : null);
            }

            for (Map.Entry<UUID, Vec3> entry : this.positions.entrySet()) {
                UUID identifier = entry.getKey();

                Entity entity = serverLevel.getEntity(identifier);

                if (entity == null) continue;

                if (!this.isInsideBarrier(entity.blockPosition())) continue;

                Vec3 pos = entry.getValue();

                entity.teleportTo(pos.x, pos.y, pos.z);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();

        LivingEntity owner = this.getOwner();

        if (owner == null) return;

        if (this.level().isClientSide()) return;

        int radius = this.getRadius();

        if (this.getTime() <= radius * 2) {
            BlockPos center = BlockPos.containing(this.position().add(0.0D, radius, 0.0D));

            for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, this.getBounds(),
                    entity -> this.isInsideBarrier(entity.blockPosition()))) {
                if (!this.positions.containsKey(entity.getUUID())) {
                    this.positions.put(entity.getUUID(), entity.position());
                }
                if (entity.getY() < center.getY()) {
                    entity.teleportTo(entity.getX(), center.getY(), entity.getZ());
                }
            }
        }

        if (this.canAttack()) {
            this.performAttack();
        }

        if (this.isCompleted() && this.pendingBuild == null) {
            if (this.getTime() % 20 == 0) {
                this.check();
            }
        }

        if (this.getTime() - 1 == 0) {
            this.createBarrier(false, null);
        } else {
            if (this.pendingBuild != null) {
                int stepDelay = this.getTime() - this.buildStart;
                LongArrayList batch = this.pendingBuild.remove(stepDelay);
                if (batch != null) {
                    int blockDelay = radius - stepDelay;
                    for (int i = 0, size = batch.size(); i < size; i++) {
                        BlockPos pos = BlockPos.of(batch.getLong(i));
                        int dx = pos.getX() - this.buildCenterX;
                        int dy = pos.getY() - this.buildCenterY;
                        int dz = pos.getZ() - this.buildCenterZ;
                        double distance = Math.sqrt((double) dx * dx + (double) dy * dy + (double) dz * dz);
                        this.createBlock(blockDelay, pos, radius, distance);
                    }
                }
                if (this.pendingBuild.isEmpty()) {
                    this.pendingBuild = null;
                }
            }

            if (this.isCompleted() && !this.isInsideBarrier(owner.blockPosition())) {
                this.discard();
            }
        }
    }
}
