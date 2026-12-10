package radon.jujutsu_kaisen.block.base;


import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TemporaryBlockEntity extends BlockEntity implements ITemporaryBlockEntity {
    @Nullable
    private BlockState original;

    @Nullable
    private CompoundTag deferred;

    @Nullable
    private CompoundTag saved;

    public TemporaryBlockEntity(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState) {
        super(pType, pPos, pBlockState);
    }

    public static boolean replacePreservingInventory(Level level, BlockPos pos, BlockState replacement, int flags,
                                                      @Nullable BlockEntity existing) {
        if (!(existing instanceof Container)) return level.setBlock(pos, replacement, flags);

        // The temporary block stores the inventory data. Detach the container before its removal callback can drop it.
        level.removeBlockEntity(pos);
        boolean replaced = level.setBlock(pos, replacement, flags);
        if (!replaced) level.setBlockEntity(existing);
        return replaced;
    }

    public void destroy() {
        if (this.level == null) return;

        BlockState original = this.getOriginal();

        if (original != null) {
            if (original.isAir()) {
                this.level.setBlock(this.getBlockPos(), Blocks.AIR.defaultBlockState(),
                        Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS);
            } else {
                this.level.setBlock(this.getBlockPos(), original,
                        Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS);

                if (this.saved != null) {
                    BlockEntity be = this.level.getBlockEntity(this.getBlockPos());

                    if (be != null) {
                        be.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, this.level.registryAccess(), this.saved));
                        be.setChanged();
                    }
                }
            }
        } else {
            this.level.setBlock(this.getBlockPos(), Blocks.AIR.defaultBlockState(),
                    Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS);
        }
    }

    @Override
    @Nullable
    public BlockState getOriginal() {
        if (this.level == null) return this.original;

        if (this.original == null && this.deferred != null) {
            this.original = NbtUtils.readBlockState(this.level.holderLookup(Registries.BLOCK), this.deferred);
            this.deferred = null;
            this.setChanged();
        }
        return this.original;
    }

    public void setOriginal(@Nullable BlockState original) {
        this.original = original;
        this.deferred = null;
    }

    @Override
    @Nullable
    public CompoundTag getSaved() {
        return this.saved;
    }

    public void setSaved(@Nullable CompoundTag saved) {
        this.saved = saved;
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);

        if (this.original != null) {
            output.store("original", CompoundTag.CODEC, NbtUtils.writeBlockState(this.original));
        } else if (this.deferred != null) {
            output.store("original", CompoundTag.CODEC, this.deferred);
        }

        if (this.saved != null) {
            output.store("saved", CompoundTag.CODEC, this.saved);
        }
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);

        this.original = null;
        this.deferred = input.read("original", CompoundTag.CODEC).orElse(null);
        this.saved = input.read("saved", CompoundTag.CODEC).orElse(null);
    }
}
