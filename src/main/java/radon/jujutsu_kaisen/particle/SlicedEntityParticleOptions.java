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

public record SlicedEntityParticleOptions(int entityId, Vector3f plane, float distance) implements ParticleOptions {
    public static final MapCodec<SlicedEntityParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
            builder -> builder.group(
                            Codec.INT.fieldOf("entityId").forGetter(options -> options.entityId),
                            ExtraCodecs.VECTOR3F.fieldOf("plane").forGetter(options -> options.plane),
                            Codec.FLOAT.fieldOf("distance").forGetter(options -> options.distance)
                    )
                    .apply(builder, SlicedEntityParticleOptions::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, SlicedEntityParticleOptions> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT,
            SlicedEntityParticleOptions::entityId,
            ByteBufCodecs.VECTOR3F,
            SlicedEntityParticleOptions::plane,
            ByteBufCodecs.FLOAT,
            SlicedEntityParticleOptions::distance,
            SlicedEntityParticleOptions::new
    );

    @Override
    public @NotNull ParticleType<?> getType() {
        return JJKParticles.SLICE.get();
    }
}
