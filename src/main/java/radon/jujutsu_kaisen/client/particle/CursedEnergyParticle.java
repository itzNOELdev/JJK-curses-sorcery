package radon.jujutsu_kaisen.client.particle;


import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.client.particle.*;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import radon.jujutsu_kaisen.particle.CursedEnergyParticleOptions;

public class CursedEnergyParticle extends SingleQuadParticle {
    private final SpriteSet sprites;

    protected CursedEnergyParticle(ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, CursedEnergyParticleOptions options, SpriteSet pSprites) {
        super(pLevel, pX, pY, pZ, pSprites.first());

        this.xd = pXSpeed;
        this.yd = pYSpeed;
        this.zd = pZSpeed;

        this.quadSize = Math.max(options.scalar(), (this.random.nextFloat() - 0.5F) * options.scalar());
        this.setSize(this.quadSize, this.quadSize);

        this.lifetime = options.lifetime();

        Vector3f color = options.color();
        this.rCol = color.x;
        this.gCol = color.y;
        this.bCol = color.z;

        this.alpha = options.opacity();

        this.hasPhysics = false;

        this.sprites = pSprites;
        this.setSpriteFromAge(this.sprites);
    }

    @Override
    public void tick() {
        super.tick();

        this.setSpriteFromAge(this.sprites);
    }

    @Override
    protected Layer getLayer() {
        return JJKParticleRenderTypes.GLOW;
    }

    public static class Provider implements ParticleProvider<CursedEnergyParticleOptions> {
        private final SpriteSet sprites;

        public Provider(SpriteSet pSprites) {
            this.sprites = pSprites;
        }

        public Particle createParticle(@NotNull CursedEnergyParticleOptions pType, @NotNull ClientLevel pLevel, double pX, double pY, double pZ,
                                       double pXSpeed, double pYSpeed, double pZSpeed, RandomSource random) {
            return new CursedEnergyParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, pType, this.sprites);
        }
    }
}