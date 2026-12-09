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

public record FireParticleOptions(float scalar, boolean glow, int lifetime) implements ParticleOptions {
    public static final MapCodec<FireParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
            builder -> builder.group(
                            Codec.FLOAT.fieldOf("scalar").forGetter(options -> options.scalar),
                            Codec.BOOL.fieldOf("glow").forGetter(options -> options.glow),
                            Codec.INT.fieldOf("lifetime").forGetter(options -> options.lifetime)
                    )
                    .apply(builder, FireParticleOptions::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, FireParticleOptions> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT,
            FireParticleOptions::scalar,
            ByteBufCodecs.BOOL,
            FireParticleOptions::glow,
            ByteBufCodecs.INT,
            FireParticleOptions::lifetime,
            FireParticleOptions::new
    );

    @Override
    public @NotNull ParticleType<?> getType() {
        return JJKParticles.FIRE.get();
    }
}
