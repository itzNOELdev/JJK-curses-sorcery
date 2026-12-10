package radon.jujutsu_kaisen.client.render.entity.projectile;

import com.mojang.math.Axis;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import radon.jujutsu_kaisen.client.render.entity.EffectRenderer;
import radon.jujutsu_kaisen.entity.projectile.LavaRockProjectile;

public class LavaRockRenderer extends EffectRenderer<LavaRockProjectile> {
    public LavaRockRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected Effect extractEffect(LavaRockProjectile pEntity, State state, float pPartialTick) {
        if (!(pEntity.level() instanceof ClientLevel level)) return null;

        BlockState block = Blocks.MAGMA_BLOCK.defaultBlockState();
        if (pEntity.level().getBlockState(pEntity.blockPosition()) == block) return null;

        MovingBlockRenderState renderState = new MovingBlockRenderState();
        BlockPos pos = BlockPos.containing(pEntity.getX(), pEntity.getBoundingBox().maxY, pEntity.getZ());
        renderState.blockState = block;
        renderState.blockPos = pos;
        renderState.randomSeedPos = pEntity.blockPosition();
        renderState.biome = level.getBiome(pos);
        renderState.cardinalLighting = level.cardinalLighting();
        renderState.lightEngine = level.getLightEngine();
        int outline = state.outlineColor;
        float time = (pEntity.getTime() + pPartialTick) * 30.0F;

        return (poses, collector, camera) -> {
            poses.pushPose();
            poses.translate(0.0D, 0.5D, 0.0D);
            poses.rotate(Axis.YP.rotationDegrees(time));
            poses.rotate(Axis.ZP.rotationDegrees(time));
            poses.translate(-0.5D, -0.5D, -0.5D);
            collector.submitMovingBlock(poses, renderState, outline);
            poses.popPose();
        };
    }
}
