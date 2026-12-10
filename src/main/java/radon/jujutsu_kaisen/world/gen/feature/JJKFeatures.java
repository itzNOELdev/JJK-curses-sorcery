package radon.jujutsu_kaisen.world.gen.feature;


import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.DeferredRegister;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.config.ConfigHolder;

public class JJKFeatures {
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES = DeferredRegister.create(Registries.FEATURE_TYPE, JujutsuKaisen.MOD_ID);

    static {
        FEATURES.register("spawn_jogo", () -> SpawnJogo.CODEC);
        FEATURES.register("spawn_dagon", () -> SpawnDagon.CODEC);
        FEATURES.register("spawn_hanami", () -> SpawnHanami.CODEC);
    }

    public static boolean isFarEnoughFromSpawn(LevelAccessor level, BlockPos pos) {
        BlockPos spawn = level.getLevelData().getRespawnData().pos();
        BlockPos relative = new BlockPos(spawn.getX(), pos.getY(), spawn.getZ());
        return !relative.closerThan(pos, ConfigHolder.SERVER.minimumSpawnDangerDistance.get());
    }
}
