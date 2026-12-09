package radon.jujutsu_kaisen.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

public record BetterSmokeParticleOptions(float scalar, int lifetime) implements ParticleOptions {
    public static final MapCodec<BetterSmokeParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
            builder -> builder.group(
                            Codec.FLOAT.fieldOf("scalar").forGetter(options -> options.scalar),
                            Codec.INT.fieldOf("lifetime").forGetter(options -> options.lifetime)
                    )
                    .apply(builder, BetterSmokeParticleOptions::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, BetterSmokeParticleOptions> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT,
            BetterSmokeParticleOptions::scalar,
            ByteBufCodecs.INT,
            BetterSmokeParticleOptions::lifetime,
            BetterSmokeParticleOptions::new
    );

    @Override
    public @NotNull ParticleType<?> getType() {
        return JJKParticles.SMOKE.get();
    }
}
