package radon.jujutsu_kaisen.block.entity;


import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class CurseSpawnerBlockEntity extends BlockEntity {
    private BlockPos pos;

    public CurseSpawnerBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(JJKBlockEntities.CURSE_SPAWNER.get(), pPos, pBlockState);
    }

    public BlockPos getPos() {
        return this.pos;
    }

    @Override
    public void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);

        output.store("pos", BlockPos.CODEC, this.pos);
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);

        this.pos = input.read("pos", BlockPos.CODEC).orElseThrow();
    }
}
