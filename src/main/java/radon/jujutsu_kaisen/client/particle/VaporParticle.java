package radon.jujutsu_kaisen.client.particle;


import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.client.particle.*;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import radon.jujutsu_kaisen.particle.VaporParticleOptions;

public class VaporParticle extends SingleQuadParticle {
    private final SpriteSet sprites;
    private final boolean glow;
    private final float opacity;

    protected VaporParticle(ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, VaporParticleOptions options, SpriteSet pSprites) {
        super(pLevel, pX, pY, pZ, pSprites.first());

        this.xd = pXSpeed;
        this.yd = pYSpeed;
        this.zd = pZSpeed;

        Vector3f color = options.color();
        this.rCol = color.x;
        this.gCol = color.y;
        this.bCol = color.z;

        this.quadSize = Math.max(options.scalar(), (this.random.nextFloat() - 0.5F) * options.scalar());
        this.setSize(this.quadSize, this.quadSize);

        this.opacity = options.opacity();

        this.glow = options.glow();

        this.lifetime = options.lifetime();

        this.sprites = pSprites;
        this.setSprite(this.sprites.get(this.random));

        this.hasPhysics = false;
    }

    @Override
    public void tick() {
        super.tick();

        this.setSprite(this.sprites.get(this.random));

        this.alpha = this.opacity * (1.0F - ((float) this.age / this.lifetime));
    }

    @Override
    protected Layer getLayer() {
        return this.glow ? JJKParticleRenderTypes.GLOW : JJKParticleRenderTypes.TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<VaporParticleOptions> {
        private final SpriteSet sprites;

        public Provider(SpriteSet pSprites) {
            this.sprites = pSprites;
        }

        public Particle createParticle(@NotNull VaporParticleOptions pType, @NotNull ClientLevel pLevel, double pX, double pY, double pZ,
                                       double pXSpeed, double pYSpeed, double pZSpeed, RandomSource random) {
            return new VaporParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, pType, this.sprites);
        }
    }
}