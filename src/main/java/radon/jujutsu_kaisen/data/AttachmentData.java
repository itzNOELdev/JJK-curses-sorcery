package radon.jujutsu_kaisen.data;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;

public interface AttachmentData extends ValueIOSerializable {
    // Preserve the root fields shared by saved attachments and the existing payload codecs.
    MapCodec<CompoundTag> FIELDS = MapCodec.assumeMapUnsafe(CompoundTag.CODEC);

    CompoundTag serializeNBT(HolderLookup.Provider registries);

    void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag);

    default HolderLookup.Provider serializationRegistries() {
        return RegistryAccess.EMPTY;
    }

    @Override
    default void serialize(ValueOutput output) {
        output.store(serializeNBT(serializationRegistries()));
    }

    @Override
    default void deserialize(ValueInput input) {
        input.read(FIELDS).ifPresent(tag -> deserializeNBT(input.lookup(), tag));
    }
}
