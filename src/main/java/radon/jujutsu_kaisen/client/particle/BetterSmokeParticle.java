package radon.jujutsu_kaisen.client.particle;


import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SmokeParticle;
import net.minecraft.client.particle.SpriteSet;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.particle.BetterSmokeParticleOptions;

public class BetterSmokeParticle extends SmokeParticle {
    protected BetterSmokeParticle(ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, BetterSmokeParticleOptions options, SpriteSet pSprites) {
        super(pLevel, pX, pY, pZ, 0.0D, 0.0D, 0.0D, options.scalar(), pSprites);

        this.gravity = 0.0F;
        this.friction = 0.98F;

        this.quadSize = Math.max(options.scalar(), (this.random.nextFloat() - 0.5F) * options.scalar());
        this.setSize(this.quadSize, this.quadSize);

        this.lifetime = options.lifetime();

        this.xd = pXSpeed;
        this.yd = pYSpeed;
        this.zd = pZSpeed;

        this.hasPhysics = false;

        this.speedUpWhenYMotionIsBlocked = false;
    }

    public static class Provider implements ParticleProvider<BetterSmokeParticleOptions> {
        private final SpriteSet sprites;

        public Provider(SpriteSet pSpriteSet) {
            this.sprites = pSpriteSet;
        }

        @Override
        public BetterSmokeParticle createParticle(@NotNull BetterSmokeParticleOptions options, @NotNull ClientLevel level, double x, double y, double z,
                                                  double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            return new BetterSmokeParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, options, this.sprites);
        }
    }
}