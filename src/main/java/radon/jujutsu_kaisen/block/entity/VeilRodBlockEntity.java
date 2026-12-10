package radon.jujutsu_kaisen.block.entity;


import net.minecraft.util.ExtraCodecs;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.config.ConfigHolder;
import radon.jujutsu_kaisen.item.veil.modifier.Modifier;
import radon.jujutsu_kaisen.item.veil.modifier.ModifierUtils;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class VeilRodBlockEntity extends BlockEntity {
    @Nullable
    private UUID ownerUUID;

    private int radius;

    private List<Modifier> modifiers;

    public VeilRodBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(JJKBlockEntities.VEIL_ROD.get(), pPos, pBlockState);

        this.radius = ConfigHolder.SERVER.minimumVeilSize.get();
        this.modifiers = new ArrayList<>();
    }

    @Nullable
    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    public void setOwnerUUID(UUID ownerUUID) {
        this.ownerUUID = ownerUUID;
        this.setChanged();
    }

    public List<Modifier> getModifiers() {
        return this.modifiers;
    }

    public int getRadius() {
        return this.radius;
    }

    public void setRadius(int radius) {
        this.radius = radius;
        this.setChanged();
    }

    @Override
    public void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);

        if (this.ownerUUID != null) {
            output.store("owner", UUIDUtil.CODEC, this.ownerUUID);
        }
        output.putInt("size", this.radius);

        if (this.modifiers != null) {
            output.store("modifiers", ExtraCodecs.NBT, ModifierUtils.serialize(this.modifiers));
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);

        input.read("owner", UUIDUtil.CODEC).ifPresent(id -> this.ownerUUID = id);
        this.radius = input.getIntOr("size", 0);

        input.read("modifiers", ExtraCodecs.NBT).flatMap(Tag::asList)
                .ifPresent(tag -> this.modifiers = ModifierUtils.deserialize(tag));
    }
}
