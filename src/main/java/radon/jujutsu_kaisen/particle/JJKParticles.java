package radon.jujutsu_kaisen.particle;


import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;

import java.util.function.Function;

public class JJKParticles {
    public static DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE,
            JujutsuKaisen.MOD_ID);

    public static DeferredHolder<ParticleType<?>, SimpleParticleType> BLACK_FLASH = PARTICLES.register("black_flash", () ->
            new SimpleParticleType(true));
    public static DeferredHolder<ParticleType<?>, ParticleType<LightningParticleOptions>> LIGHTNING = register("lightning", false,
            type -> LightningParticleOptions.CODEC,
            type -> LightningParticleOptions.STREAM_CODEC);
    public static DeferredHolder<ParticleType<?>, ParticleType<TravelParticleOptions>> TRAVEL = register("travel", false,
            type -> TravelParticleOptions.CODEC,
            type -> TravelParticleOptions.STREAM_CODEC);
    public static DeferredHolder<ParticleType<?>, ParticleType<VaporParticleOptions>> VAPOR = register("vapor", false,
            type -> VaporParticleOptions.CODEC,
            type -> VaporParticleOptions.STREAM_CODEC);
    public static DeferredHolder<ParticleType<?>, ParticleType<CursedEnergyParticleOptions>> CURSED_ENERGY = register("cursed_energy", false,
            type -> CursedEnergyParticleOptions.CODEC,
            type -> CursedEnergyParticleOptions.STREAM_CODEC);
    public static DeferredHolder<ParticleType<?>, ParticleType<MirageParticleOptions>> MIRAGE = register("mirage", false,
            type -> MirageParticleOptions.CODEC,
            type -> MirageParticleOptions.STREAM_CODEC);
    public static DeferredHolder<ParticleType<?>, ParticleType<ProjectionParticleOptions>> PROJECTION = register("projection", false,
            type -> ProjectionParticleOptions.CODEC,
            type -> ProjectionParticleOptions.STREAM_CODEC);
    public static DeferredHolder<ParticleType<?>, ParticleType<EmittingLightningParticleOptions>> EMITTING_LIGHTNING = register("emitting_lightning", false,
            type -> EmittingLightningParticleOptions.CODEC,
            type -> EmittingLightningParticleOptions.STREAM_CODEC);
    public static DeferredHolder<ParticleType<?>, ParticleType<FireParticleOptions>> FIRE = register("fire", false,
            type -> FireParticleOptions.CODEC, type -> FireParticleOptions.STREAM_CODEC);
    public static DeferredHolder<ParticleType<?>, ParticleType<BetterSmokeParticleOptions>> SMOKE = register("smoke", false,
            type -> BetterSmokeParticleOptions.CODEC, type -> BetterSmokeParticleOptions.STREAM_CODEC);
    public static DeferredHolder<ParticleType<?>, SimpleParticleType> CURSED_SPEECH = PARTICLES.register("cursed_speech", () ->
            new SimpleParticleType(true));
    public static DeferredHolder<ParticleType<?>, SimpleParticleType> SLASH = PARTICLES.register("slash", () ->
            new SimpleParticleType(true));
    public static DeferredHolder<ParticleType<?>, ParticleType<SlicedEntityParticleOptions>> SLICE = register("slice", false,
            type -> SlicedEntityParticleOptions.CODEC, type -> SlicedEntityParticleOptions.STREAM_CODEC);

    private static <T extends ParticleOptions> DeferredHolder<ParticleType<?>, ParticleType<T>> register(
            String pName,
            boolean pOverrideLimiter,
            final Function<ParticleType<T>, MapCodec<T>> pCodecGetter,
            final Function<ParticleType<T>, StreamCodec<? super RegistryFriendlyByteBuf, T>> pStreamCodecGetter
    ) {
        return PARTICLES.register(pName, () -> new ParticleType<T>(pOverrideLimiter) {
            @Override
            public @NotNull MapCodec<T> codec() {
                return pCodecGetter.apply(this);
            }

            @Override
            public @NotNull StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
                return pStreamCodecGetter.apply(this);
            }
        });
    }
}
