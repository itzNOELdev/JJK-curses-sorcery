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

public record MirageParticleOptions(int entityId) implements ParticleOptions {
    public static final MapCodec<MirageParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
            builder -> builder.group(
                            Codec.INT.fieldOf("entityId").forGetter(options -> options.entityId)
                    )
                    .apply(builder, MirageParticleOptions::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, MirageParticleOptions> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT,
            MirageParticleOptions::entityId,
            MirageParticleOptions::new
    );

    @Override
    public @NotNull ParticleType<?> getType() {
        return JJKParticles.MIRAGE.get();
    }
}
