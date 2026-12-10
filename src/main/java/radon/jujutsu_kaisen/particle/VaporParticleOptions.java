package radon.jujutsu_kaisen.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import radon.jujutsu_kaisen.network.codec.JJKByteBufCodecs;

public record VaporParticleOptions(Vector3f color, float scalar, float opacity, boolean glow,
                      int lifetime) implements ParticleOptions {
    public static final MapCodec<VaporParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
            builder -> builder.group(
                            ExtraCodecs.VECTOR3F.xmap(Vector3f::new, value -> value).fieldOf("color").forGetter(options -> options.color),
                            Codec.FLOAT.fieldOf("scalar").forGetter(options -> options.scalar),
                            Codec.FLOAT.fieldOf("opacity").forGetter(options -> options.opacity),
                            Codec.BOOL.fieldOf("glow").forGetter(options -> options.glow),
                            Codec.INT.fieldOf("lifetime").forGetter(options -> options.lifetime)
                    )
                    .apply(builder, VaporParticleOptions::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, VaporParticleOptions> STREAM_CODEC = StreamCodec.composite(
            JJKByteBufCodecs.VECTOR3F,
            VaporParticleOptions::color,
            ByteBufCodecs.FLOAT,
            VaporParticleOptions::scalar,
            ByteBufCodecs.FLOAT,
            VaporParticleOptions::opacity,
            ByteBufCodecs.BOOL,
            VaporParticleOptions::glow,
            ByteBufCodecs.INT,
            VaporParticleOptions::lifetime,
            VaporParticleOptions::new
    );

    @Override
    public @NotNull ParticleType<?> getType() {
        return JJKParticles.VAPOR.get();
    }
}
