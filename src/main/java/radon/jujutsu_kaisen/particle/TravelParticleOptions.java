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

public record TravelParticleOptions(Vec3 target, Vector3f color, float scalar, float opacity, boolean glow, boolean fade,
                      int lifetime) implements ParticleOptions {
    public static final MapCodec<TravelParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
            builder -> builder.group(
                            Vec3.CODEC.fieldOf("target").forGetter(options -> options.target),
                            ExtraCodecs.VECTOR3F.xmap(Vector3f::new, value -> value).fieldOf("color").forGetter(options -> options.color),
                            Codec.FLOAT.fieldOf("scalar").forGetter(options -> options.scalar),
                            Codec.FLOAT.fieldOf("opacity").forGetter(options -> options.opacity),
                            Codec.BOOL.fieldOf("glow").forGetter(options -> options.glow),
                            Codec.BOOL.fieldOf("fade").forGetter(options -> options.fade),
                            Codec.INT.fieldOf("lifetime").forGetter(options -> options.lifetime)
                    )
                    .apply(builder, TravelParticleOptions::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, TravelParticleOptions> STREAM_CODEC = StreamCodec.composite(
            JJKByteBufCodecs.VEC3,
            TravelParticleOptions::target,
            JJKByteBufCodecs.VECTOR3F,
            TravelParticleOptions::color,
            ByteBufCodecs.FLOAT,
            TravelParticleOptions::scalar,
            ByteBufCodecs.FLOAT,
            TravelParticleOptions::opacity,
            ByteBufCodecs.BOOL,
            TravelParticleOptions::glow,
            ByteBufCodecs.BOOL,
            TravelParticleOptions::fade,
            ByteBufCodecs.INT,
            TravelParticleOptions::lifetime,
            TravelParticleOptions::new
    );

    @Override
    public @NotNull ParticleType<?> getType() {
        return JJKParticles.TRAVEL.get();
    }
}
