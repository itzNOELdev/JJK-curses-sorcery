package radon.jujutsu_kaisen.block.entity;


import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.block.base.TemporaryBlockEntity;
import radon.jujutsu_kaisen.entity.domain.DomainExpansionEntity;

import java.util.UUID;

public class DomainBlockEntity extends TemporaryBlockEntity {
    private boolean initialized;
    protected UUID identifier;

    private int death;

    public DomainBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(JJKBlockEntities.DOMAIN.get(), pPos, pBlockState);
    }

    public DomainBlockEntity(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState) {
        super(pType, pPos, pBlockState);
    }

    public static void tick(Level pLevel, BlockPos pPos, BlockState pState, DomainBlockEntity pBlockEntity) {
        if (pBlockEntity.isParentMissing((ServerLevel) pLevel)) {
            pBlockEntity.death--;
        }

        if (pBlockEntity.death <= 0) {
            pBlockEntity.destroy();
        }
    }

    public boolean isParentMissing(ServerLevel level) {
        return this.identifier == null || !(level.getEntity(this.identifier) instanceof DomainExpansionEntity domain) ||
                domain.isRemoved();
    }

    @Override
    public void onLoad() {
        super.onLoad();

        if (this.initialized && this.level instanceof ServerLevel serverLevel && this.isParentMissing(serverLevel)) {
            serverLevel.scheduleTick(this.worldPosition, this.getBlockState().getBlock(), Math.max(1, this.death));
        }
    }

    @Nullable
    public UUID getIdentifier() {
        return this.identifier;
    }

    public void create(UUID identifier, int delay, BlockState state, CompoundTag saved) {
        this.initialized = true;
        this.identifier = identifier;
        this.death = delay;
        this.setOriginal(state);
        this.setSaved(saved);
        this.setChanged();
    }

    @Override
    public void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);

        output.putBoolean("initialized", this.initialized);

        if (this.initialized) {
            output.store("identifier", UUIDUtil.CODEC, this.identifier);
            output.putInt("death", this.death);
        }
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);

        this.initialized = input.getBooleanOr("initialized", false);

        if (this.initialized) {
            this.identifier = input.read("identifier", UUIDUtil.CODEC).orElseThrow();
            this.death = input.getIntOr("death", 0);
        }
    }
}