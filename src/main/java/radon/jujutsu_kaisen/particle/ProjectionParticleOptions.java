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

public record ProjectionParticleOptions(int entityId, float yaw) implements ParticleOptions {
    public static final MapCodec<ProjectionParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
            builder -> builder.group(
                            Codec.INT.fieldOf("entityId").forGetter(options -> options.entityId),
                            Codec.FLOAT.fieldOf("yaw").forGetter(options -> options.yaw)
                    )
                    .apply(builder, ProjectionParticleOptions::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, ProjectionParticleOptions> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT,
            ProjectionParticleOptions::entityId,
            ByteBufCodecs.FLOAT,
            ProjectionParticleOptions::yaw,
            ProjectionParticleOptions::new
    );

    @Override
    public @NotNull ParticleType<?> getType() {
        return JJKParticles.PROJECTION.get();
    }
}
