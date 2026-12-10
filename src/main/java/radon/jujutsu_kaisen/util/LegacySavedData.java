package radon.jujutsu_kaisen.util;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.LevelResource;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public final class LegacySavedData {
    private LegacySavedData() {
    }

    public static <T> Optional<T> load(@Nullable ServerLevel level, Identifier id, Codec<T> codec) {
        return load(level, id, id.getPath(), codec);
    }

    public static <T> Optional<T> load(@Nullable ServerLevel level, Identifier id, String legacyName, Codec<T> codec) {
        if (level == null) return Optional.empty();

        Path world = level.getServer().getWorldPath(LevelResource.ROOT);
        Path dimension = DimensionType.getStorageFolder(level.dimension(), world);
        Path target = id.withSuffix(".dat").resolveAgainst(dimension.resolve("data"));
        if (Files.exists(target)) return Optional.empty();

        Path legacyDimension;
        if (level.dimension() == Level.OVERWORLD) {
            legacyDimension = world;
        } else if (level.dimension() == Level.NETHER) {
            legacyDimension = world.resolve("DIM-1");
        } else if (level.dimension() == Level.END) {
            legacyDimension = world.resolve("DIM1");
        } else {
            legacyDimension = dimension;
        }

        Path legacy = legacyDimension.resolve("data").resolve(legacyName + ".dat");
        if (!Files.exists(legacy)) return Optional.empty();

        try {
            CompoundTag content = NbtIo.readCompressed(legacy, NbtAccounter.unlimitedHeap()).getCompoundOrEmpty("data");
            return Optional.of(codec.parse(level.registryAccess().createSerializationContext(NbtOps.INSTANCE), content).getOrThrow());
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read legacy JJK saved data " + legacy, e);
        }
    }
}
