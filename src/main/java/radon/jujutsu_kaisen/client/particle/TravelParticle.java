package radon.jujutsu_kaisen.client.particle;


import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import radon.jujutsu_kaisen.particle.TravelParticleOptions;


public class TravelParticle extends SingleQuadParticle {
    private final SpriteSet sprites;
    private final Vec3 target;
    private final boolean glow;
    private final boolean fade;
    private final float opacity;

    protected TravelParticle(ClientLevel pLevel, double pX, double pY, double pZ, TravelParticleOptions options, SpriteSet pSprites) {
        super(pLevel, pX, pY, pZ, pSprites.first());

        this.quadSize = Math.max(options.scalar(), (this.random.nextFloat() - 0.5F) * options.scalar());
        this.setSize(this.quadSize, this.quadSize);

        this.lifetime = options.lifetime();

        this.target = options.target();

        Vector3f color = options.color();
        this.rCol = color.x;
        this.gCol = color.y;
        this.bCol = color.z;

        this.opacity = options.opacity();

        this.glow = options.glow();

        this.fade = options.fade();

        if (this.fade) this.alpha = this.opacity * (1.0F - ((float) this.age / this.lifetime));

        this.sprites = pSprites;

        this.setSprite(this.sprites.get(this.level.getRandom()));
    }

    @Override
    public void tick() {
        super.tick();

        this.setSprite(this.sprites.get(this.level.getRandom()));

        if (this.fade) this.alpha = this.opacity * (1.0F - ((float) this.age / this.lifetime));

        Vec3 pos = new Vec3(this.x, this.y, this.z);
        Vec3 direction = this.target.subtract(pos);

        double factor = (double) this.age / this.lifetime;

        Vec3 newPos = pos.add(direction.scale(factor));
        this.setPos(newPos.x, newPos.y, newPos.z);
    }

    @Override
    protected Layer getLayer() {
        return this.glow ? JJKParticleRenderTypes.GLOW : JJKParticleRenderTypes.TRANSLUCENT;
    }


    public static class Provider implements ParticleProvider<TravelParticleOptions> {
        private final SpriteSet sprites;

        public Provider(SpriteSet pSpriteSet) {
            this.sprites = pSpriteSet;
        }

        @Override
        public TravelParticle createParticle(@NotNull TravelParticleOptions options, @NotNull ClientLevel level, double x, double y, double z,
                                             double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            return new TravelParticle(level, x, y, z, options, this.sprites);
        }
    }
}
