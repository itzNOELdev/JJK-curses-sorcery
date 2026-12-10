package radon.jujutsu_kaisen.world.gen.feature;


import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import radon.jujutsu_kaisen.config.ConfigHolder;
import radon.jujutsu_kaisen.entity.registry.JJKEntities;

public class SpawnHanami implements Feature {
    public static final MapCodec<SpawnHanami> CODEC = MapCodec.unit(SpawnHanami::new);

    @Override
    public MapCodec<SpawnHanami> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        BlockPos pos = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, origin.offset(8, 0, 8));

        if (JJKFeatures.isFarEnoughFromSpawn(level, pos)) {
            if (random.nextInt(ConfigHolder.SERVER.disasterCurseRarity.get() + 1) == 0) {
                JJKEntities.HANAMI.get().spawn(level.getLevel(), pos, EntitySpawnReason.SPAWNER);
            }
        }
        return true;
    }
}
