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
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import radon.jujutsu_kaisen.network.codec.JJKByteBufCodecs;

public record EmittingLightningParticleOptions(Vector3f color, Vec3 direction, float scalar, int lifetime) implements ParticleOptions {
    public static final MapCodec<EmittingLightningParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
            builder -> builder.group(
                            ExtraCodecs.VECTOR3F.xmap(Vector3f::new, value -> value).fieldOf("color").forGetter(options -> options.color),
                            Vec3.CODEC.fieldOf("direction").forGetter(options -> options.direction),
                            Codec.FLOAT.fieldOf("scalar").forGetter(options -> options.scalar),
                            Codec.INT.fieldOf("lifetime").forGetter(options -> options.lifetime)
                    )
                    .apply(builder, EmittingLightningParticleOptions::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, EmittingLightningParticleOptions> STREAM_CODEC = StreamCodec.composite(
            JJKByteBufCodecs.VECTOR3F,
            EmittingLightningParticleOptions::color,
            JJKByteBufCodecs.VEC3,
            EmittingLightningParticleOptions::direction,
            ByteBufCodecs.FLOAT,
            EmittingLightningParticleOptions::scalar,
            ByteBufCodecs.INT,
            EmittingLightningParticleOptions::lifetime,
            EmittingLightningParticleOptions::new
    );

    @Override
    public @NotNull ParticleType<?> getType() {
        return JJKParticles.EMITTING_LIGHTNING.get();
    }
}
