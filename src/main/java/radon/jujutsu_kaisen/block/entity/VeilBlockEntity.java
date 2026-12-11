package radon.jujutsu_kaisen.block.entity;


import net.minecraft.nbt.ListTag;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.block.base.TemporaryBlockEntity;
import radon.jujutsu_kaisen.entity.VeilEntity;
import radon.jujutsu_kaisen.item.veil.modifier.Modifier;
import radon.jujutsu_kaisen.item.veil.modifier.ModifierUtils;
import radon.jujutsu_kaisen.util.VeilUtil;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class VeilBlockEntity extends TemporaryBlockEntity {
    private boolean initialized;

    @Nullable
    private UUID parentUUID;

    @Nullable
    private UUID ownerUUID;

    private int size;

    private List<Modifier> modifiers;

    private int death;

    public VeilBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(JJKBlockEntities.VEIL.get(), pPos, pBlockState);

        this.modifiers = new ArrayList<>();
    }

    public static void tick(Level pLevel, BlockPos pPos, BlockState pState, VeilBlockEntity pBlockEntity) {
        if (pBlockEntity.isParentMissing((ServerLevel) pLevel)) {
            --pBlockEntity.death;
        }

        if (pBlockEntity.death <= 0) {
            pBlockEntity.destroy();
        }
    }

    public boolean isParentMissing(ServerLevel level) {
        return this.parentUUID == null || !(level.getEntity(this.parentUUID) instanceof VeilEntity veil) || veil.isRemoved() || !veil.isAlive();
    }

    @Override
    public void onLoad() {
        super.onLoad();

        if (this.initialized && this.level instanceof ServerLevel serverLevel && this.isParentMissing(serverLevel)) {
            serverLevel.scheduleTick(this.worldPosition, this.getBlockState().getBlock(), Math.max(1, this.death));
        }
    }

    @Nullable
    public UUID getParentUUID() {
        return this.parentUUID;
    }

    @Nullable
    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    public boolean isAllowed(Entity entity) {
        return VeilUtil.isAllowed(entity, this.ownerUUID, this.modifiers);
    }

    public void create(UUID parentUUID, UUID ownerUUID, int delay, int size, List<Modifier> modifiers, BlockState state, CompoundTag saved) {
        this.initialized = true;
        this.parentUUID = parentUUID;
        this.ownerUUID = ownerUUID;
        this.death = delay;
        this.size = size;
        this.modifiers = modifiers;
        this.setOriginal(state);
        this.setSaved(saved);
        this.setChanged();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.@NotNull Provider pRegistries) {
        return this.saveWithoutMetadata(pRegistries);
    }

    private void markUpdated() {
        this.setChanged();

        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    public void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);

        output.putBoolean("initialized", this.initialized);

        if (this.initialized) {
            output.putInt("death", this.death);

            if (this.parentUUID != null) {
                output.store("parent", UUIDUtil.CODEC, this.parentUUID);
            }
            if (this.ownerUUID != null) {
                output.store("owner", UUIDUtil.CODEC, this.ownerUUID);
            }
            output.putInt("size", this.size);
            output.store("modifiers", ExtraCodecs.NBT, ModifierUtils.serialize(this.modifiers));
        }
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);

        this.initialized = input.getBooleanOr("initialized", false);

        if (this.initialized) {
            this.death = input.getIntOr("death", 0);

            input.read("parent", UUIDUtil.CODEC).ifPresent(id -> this.parentUUID = id);
            input.read("owner", UUIDUtil.CODEC).ifPresent(id -> this.ownerUUID = id);
            this.size = input.getIntOr("size", 0);
            this.modifiers = ModifierUtils.deserialize(input.read("modifiers", ExtraCodecs.NBT).flatMap(Tag::asList).orElseGet(ListTag::new));
        }

        if (this.level != null) {
            this.markUpdated();
        }
    }
}
