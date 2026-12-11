package radon.jujutsu_kaisen.client.render.entity.projectile;


import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.client.render.entity.EffectRenderer;
import radon.jujutsu_kaisen.entity.projectile.RedProjectile;

public class RedRenderer extends EffectRenderer<RedProjectile> {
    public RedRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
    }

    @Override
    protected Effect extractEffect(RedProjectile pEntity, State state, float pPartialTick) {
        return null;
    }

    @Override
    protected int getBlockLightLevel(@NotNull RedProjectile pEntity, @NotNull BlockPos pPos) {
        return 15;
    }
}