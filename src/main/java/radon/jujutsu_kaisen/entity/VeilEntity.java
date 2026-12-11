package radon.jujutsu_kaisen.entity;


import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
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
import radon.jujutsu_kaisen.block.JJKBlocks;
import radon.jujutsu_kaisen.block.VeilBlock;
import radon.jujutsu_kaisen.block.base.DomainTeardownScheduler;
import radon.jujutsu_kaisen.block.base.ITemporaryBlockEntity;
import radon.jujutsu_kaisen.block.base.TemporaryBlockEntity;
import radon.jujutsu_kaisen.block.entity.VeilBlockEntity;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;
import radon.jujutsu_kaisen.data.sorcerer.ISorcererData;
import radon.jujutsu_kaisen.data.sorcerer.Trait;
import radon.jujutsu_kaisen.entity.curse.CursedSpirit;
import radon.jujutsu_kaisen.entity.registry.JJKEntities;
import radon.jujutsu_kaisen.item.veil.modifier.ColorModifier;
import radon.jujutsu_kaisen.item.veil.modifier.Modifier;
import radon.jujutsu_kaisen.item.veil.modifier.ModifierUtils;
import radon.jujutsu_kaisen.network.packet.s2c.SyncSorcererDataS2CPacket;

import java.util.List;
import java.util.UUID;

public class VeilEntity extends JJKEntity implements IVeil {
    private static final EntityDataAccessor<Integer> DATA_TIME = SynchedEntityData.defineId(VeilEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_RADIUS = SynchedEntityData.defineId(VeilEntity.class, EntityDataSerializers.INT);

    private static final float COST = 0.0001F;
    private static final int CHECK_INTERVAL = 20;
    private static final int HEAL_INTERVAL = 5 * 20;

    @Nullable
    private UUID ownerUUID;
    @Nullable
    private LivingEntity cachedOwner;

    private List<Modifier> modifiers;

    @Nullable
    private BlockPos center;

    private int total;
    private final LongArrayList placedPositions = new LongArrayList();

    public VeilEntity(EntityType<?> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public VeilEntity(LivingEntity owner, Vec3 pos, int radius, List<Modifier> modifiers) {
        super(JJKEntities.VEIL.get(), owner.level());

        this.setOwner(owner);

        this.setPos(pos.subtract(0.0D, radius, 0.0D));

        this.setRadius(radius);

        this.modifiers = modifiers;
    }

    public VeilEntity(LivingEntity owner, Vec3 pos, int radius, List<Modifier> modifiers, @Nullable BlockPos center) {
        this(owner, pos, radius, modifiers);

        this.center = center;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder pBuilder) {
        pBuilder.define(DATA_TIME, 0);
        pBuilder.define(DATA_RADIUS, 0);
    }

    public int getTime() {
        return this.entityData.get(DATA_TIME);
    }

    public void setTime(int time) {
        this.entityData.set(DATA_TIME, time);
    }

    public int getRadius() {
        return this.entityData.get(DATA_RADIUS);
    }

    public void setRadius(int radius) {
        this.entityData.set(DATA_RADIUS, radius);
    }

    @Override
    public void addAdditionalSaveData(@NotNull ValueOutput output) {
        if (this.ownerUUID != null) {
            output.store("owner", UUIDUtil.CODEC, this.ownerUUID);
        }
        output.putInt("total", this.total);
        output.putInt("time", this.getTime());
        output.putInt("radius", this.getRadius());
        output.store("modifiers", ExtraCodecs.NBT, ModifierUtils.serialize(this.modifiers));

        if (this.center != null) {
            output.store("center", BlockPos.CODEC, this.center);
        }
    }

    @Override
    public void readAdditionalSaveData(@NotNull ValueInput input) {
        input.read("owner", UUIDUtil.CODEC).ifPresent(id -> this.ownerUUID = id);
        this.total = input.getIntOr("total", 0);
        this.setTime(input.getIntOr("time", 0));
        this.setRadius(input.getIntOr("radius", 0));
        this.modifiers = ModifierUtils.deserialize(input.read("modifiers", ExtraCodecs.NBT).flatMap(Tag::asList).orElseGet(ListTag::new));

        input.read("center", BlockPos.CODEC).ifPresent(pos -> this.center = pos);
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
    public boolean isBarrier(BlockPos pos) {
        int radius = this.getRadius();
        int dx = pos.getX() - Mth.floor(this.getX());
        int dy = pos.getY() - Mth.floor(this.getY() + radius);
        int dz = pos.getZ() - Mth.floor(this.getZ());
        long distSq = (long) dx * dx + (long) dy * dy + (long) dz * dz;
        long maxSq = (long) radius * radius;
        if (radius <= 1) return distSq <= maxSq;
        long inner = radius - 1L;
        return distSq >= inner * inner && distSq <= maxSq;
    }

    @Override
    public boolean isInsideBarrier(BlockPos pos) {
        int radius = this.getRadius();
        if (radius <= 1) return false;
        int dx = pos.getX() - Mth.floor(this.getX());
        int dy = pos.getY() - Mth.floor(this.getY() + radius);
        int dz = pos.getZ() - Mth.floor(this.getZ());
        long distSq = (long) dx * dx + (long) dy * dy + (long) dz * dz;
        long inner = radius - 1L;
        return distSq < inner * inner;
    }

    @Override
    public boolean isBarrierOrInside(BlockPos pos) {
        return this.isBarrier(pos) || this.isInsideBarrier(pos);
    }

    @Override
    public AABB getBounds() {
        return this.getBoundingBox();
    }

    @Override
    public List<Modifier> getModifiers() {
        return this.modifiers;
    }

    @Override
    public @NotNull Vec3 getDeltaMovement() {
        return Vec3.ZERO;
    }

    @Override
    protected boolean updateFluidInteraction() {
        return false;
    }

    private boolean charge(LivingEntity owner) {
        // Creating a new veil block consumes cursed energy from the caster
        if (!(owner instanceof Player player) || !player.getAbilities().instabuild) {
            IJujutsuCapability cap = owner.getCapability(JujutsuCapabilityHandler.INSTANCE);

            if (cap == null) return false;

            ISorcererData data = cap.getSorcererData();

            float cost = COST * (data.hasTrait(Trait.SIX_EYES) ? 0.5F : 1.0F);

            if (data.getEnergy() < cost) return false;

            data.useEnergy(cost);

            if (owner instanceof ServerPlayer player) {
                PacketDistributor.sendToPlayer(player, new SyncSorcererDataS2CPacket(data.serializeNBT(player.registryAccess())));
            }
        }
        return true;
    }

    private void createBarrier(boolean heal) {
        if (heal) {
            this.total = 0;
        } else if (this.getTime() - 1 == 0) {
            this.total = 0;
        }

        LivingEntity owner = this.getOwner();

        if (owner == null) return;

        boolean free = owner instanceof Player player && player.getAbilities().instabuild;
        ISorcererData energyData = null;
        float blockCost = 0.0F;
        if (!free) {
            IJujutsuCapability cap = owner.getCapability(JujutsuCapabilityHandler.INSTANCE);
            if (cap == null) return;
            energyData = cap.getSorcererData();
            blockCost = COST * (energyData.hasTrait(Trait.SIX_EYES) ? 0.5F : 1.0F);
        }

        BlockState replacement = JJKBlocks.VEIL.get().defaultBlockState();

        for (Modifier modifier : this.modifiers) {
            if (modifier.getType() == Modifier.Type.COLOR) {
                replacement = replacement.setValue(VeilBlock.COLOR, ((ColorModifier) modifier).getColor());
            } else if (modifier.getType() == Modifier.Type.TRANSPARENT) {
                replacement = replacement.setValue(VeilBlock.TRANSPARENT, true);
            }
        }

        int radius = this.getRadius();
        int rSq = radius * radius;
        int minSq = radius <= 1 ? 0 : (radius - 1) * (radius - 1);

        int cx = Mth.floor(this.getX());
        int cy = Mth.floor(this.getY() + radius);
        int cz = Mth.floor(this.getZ());

        int time = this.getTime();
        if (time - 1 == 0) {
            int diameter = radius * 2;

            for (CursedSpirit curse : this.level().getEntitiesOfClass(CursedSpirit.class,
                    AABB.ofSize(Vec3.atCenterOf(this.blockPosition()), diameter, diameter, diameter))) {
                curse.setHiding(false);
            }
        }

        float spentEnergy = 0.0F;
        BlockPos.MutableBlockPos mPos = new BlockPos.MutableBlockPos();

        for (int y = radius; y >= -radius; y--) {
            int delay = Math.abs(y - radius);

            if (!heal) {
                if (time < delay) break;
                if (time > 1 && delay != time) continue;
            }

            int ySq = y * y;
            for (int x = -radius; x <= radius; x++) {
                int xySq = x * x + ySq;
                if (xySq >= rSq) continue;
                for (int z = -radius; z <= radius; z++) {
                    int distSq = xySq + z * z;
                    if (distSq >= minSq && distSq < rSq) {
                        mPos.set(cx + x, cy + y, cz + z);

                        if (!this.level().isInWorldBounds(mPos)) continue;

                        BlockState state = this.level().getBlockState(mPos);

                        if (state.is(Blocks.BEDROCK)) continue;

                        if (!this.isOwned(mPos)) continue;

                        BlockPos pos = mPos.immutable();
                        BlockEntity existing = this.level().getBlockEntity(pos);

                        CompoundTag saved = null;

                        if (existing != null && !(existing instanceof ITemporaryBlockEntity)) {
                            saved = existing.saveWithFullMetadata(this.registryAccess());
                        }

                        if (existing instanceof VeilBlockEntity be) {
                            this.total++;

                            if (be.getParentUUID() != null && be.getParentUUID().equals(this.getUUID())) continue;
                        } else {
                            if (!free && (energyData.getEnergy() - spentEnergy) < blockCost) continue;

                            if (TemporaryBlockEntity.replacePreservingInventory(this.level(), pos, replacement,
                                    Block.UPDATE_CLIENTS | Block.UPDATE_NEIGHBORS, existing)) {
                                if (!free) {
                                    spentEnergy += blockCost;
                                }
                                this.total++;
                                this.placedPositions.add(pos.asLong());
                            }
                        }

                        if (existing instanceof ITemporaryBlockEntity tmp) {
                            state = tmp.getOriginal();
                            saved = tmp.getSaved();
                        }

                        if (this.level().getBlockEntity(pos) instanceof VeilBlockEntity be) {
                            be.create(this.getUUID(), this.ownerUUID, (radius * 2) - delay, radius, this.modifiers, state, saved);
                        }
                    }
                }
            }
        }

        if (!free && spentEnergy > 0.0F) {
            energyData.useEnergy(spentEnergy);
            if (owner instanceof ServerPlayer player) {
                PacketDistributor.sendToPlayer(player, new SyncSorcererDataS2CPacket(energyData.serializeNBT(player.registryAccess())));
            }
        }
    }

    private void check() {
        if (this.center != null) {
            if (!this.level().getBlockState(this.center).is(JJKBlocks.VEIL_ROD)) {
                this.discard();
                return;
            }
        }

        int count = 0;

        int radius = this.getRadius();
        int rSq = radius * radius;
        int minSq = radius <= 1 ? 0 : (radius - 1) * (radius - 1);

        int cx = Mth.floor(this.getX());
        int cy = Mth.floor(this.getY() + radius);
        int cz = Mth.floor(this.getZ());
        BlockPos.MutableBlockPos mPos = new BlockPos.MutableBlockPos();

        for (int x = -radius; x <= radius; x++) {
            int xSq = x * x;
            for (int y = -radius; y <= radius; y++) {
                int xySq = xSq + y * y;
                if (xySq >= rSq) continue;
                for (int z = -radius; z <= radius; z++) {
                    int distSq = xySq + z * z;
                    if (distSq >= minSq && distSq < rSq) {
                        mPos.set(cx + x, cy + y, cz + z);
                        if (this.level().getBlockEntity(mPos) instanceof VeilBlockEntity) count++;
                    }
                }
            }
        }

        if (this.total > 0 && (float) count / this.total < 0.75F) {
            this.discard();
        }
    }

    @Override
    public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> pKey) {
        super.onSyncedDataUpdated(pKey);
        if (DATA_RADIUS.equals(pKey)) {
            this.refreshDimensions();
        }
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        this.refreshDimensions();

        if (!this.level().isClientSide()) {
            VeilHandler.barrier(this.level().dimension(), this.getUUID());
        }
    }

    @Override
    public @NotNull EntityDimensions getDimensions(@NotNull Pose pPose) {
        int radius = this.getRadius() * 2;
        return EntityDimensions.fixed(radius, radius);
    }

    @Override
    public void remove(@NotNull RemovalReason pReason) {
        super.remove(pReason);

        if (this.level() instanceof ServerLevel serverLevel) {
            if (this.placedPositions.isEmpty()) {
                int radius = this.getRadius();
                int cx = Mth.floor(this.getX());
                int cy = Mth.floor(this.getY() + radius);
                int cz = Mth.floor(this.getZ());
                int rSq = radius * radius;
                int minSq = radius <= 1 ? 0 : (radius - 1) * (radius - 1);
                BlockPos.MutableBlockPos mPos = new BlockPos.MutableBlockPos();
                LongArrayList fallback = new LongArrayList();
                for (int x = -radius; x <= radius; x++) {
                    int x2 = x * x;
                    for (int y = -radius; y <= radius; y++) {
                        int xy2 = x2 + y * y;
                        if (xy2 > rSq) continue;
                        for (int z = -radius; z <= radius; z++) {
                            int distSq = xy2 + z * z;
                            if (distSq < minSq || distSq >= rSq) continue;
                            mPos.set(cx + x, cy + y, cz + z);
                            if (serverLevel.isLoaded(mPos) && serverLevel.getBlockEntity(mPos) instanceof VeilBlockEntity be
                                    && this.getUUID().equals(be.getParentUUID())) {
                                fallback.add(mPos.asLong());
                            }
                        }
                    }
                }
                DomainTeardownScheduler.enqueue(serverLevel, this.getUUID(), fallback);
            } else {
                DomainTeardownScheduler.enqueue(serverLevel, this.getUUID(), this.placedPositions);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();

        this.setTime(this.getTime() + 1);

        if (this.level().isClientSide()) return;

        int radius = this.getRadius();
        boolean completed = this.getTime() > radius * 2;

        if (completed) {
            if (this.getTime() % CHECK_INTERVAL == 0) {
                this.check();
            }

            if (this.getTime() % HEAL_INTERVAL == 0) {
                this.createBarrier(true);
            }
        } else {
            this.createBarrier(false);
        }
    }
}
