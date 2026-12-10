package radon.jujutsu_kaisen.client.render.entity.effect;

import com.mojang.math.Axis;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import radon.jujutsu_kaisen.client.render.entity.EffectRenderer;
import radon.jujutsu_kaisen.entity.effect.ForestDashEntity;

public class ForestDashRenderer extends EffectRenderer<ForestDashEntity> {
    public ForestDashRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected Effect extractEffect(ForestDashEntity pEntity, State state, float pPartialTick) {
        if (!(pEntity.level() instanceof ClientLevel level)) return null;

        BlockState block = Blocks.OAK_WOOD.defaultBlockState();
        MovingBlockRenderState renderState = new MovingBlockRenderState();
        BlockPos pos = BlockPos.containing(pEntity.getX(), pEntity.getBoundingBox().maxY, pEntity.getZ());
        renderState.blockState = block;
        renderState.blockPos = pos;
        renderState.randomSeedPos = pEntity.blockPosition();
        renderState.biome = level.getBiome(pos);
        renderState.cardinalLighting = level.cardinalLighting();
        renderState.lightEngine = level.getLightEngine();
        int outline = state.outlineColor;
        float yaw = Mth.lerp(pPartialTick, pEntity.yRotO, pEntity.getYRot());
        float pitch = Mth.lerp(pPartialTick, pEntity.xRotO, pEntity.getXRot());
        float height = pEntity.getBbHeight();

        return (poses, collector, camera) -> {
            poses.pushPose();
            poses.translate(0.0F, height / 2, 0.0F);
            poses.scale(ForestDashEntity.SIZE, ForestDashEntity.SIZE, ForestDashEntity.SIZE);
            poses.rotate(Axis.YP.rotationDegrees(yaw));
            poses.rotate(Axis.XP.rotationDegrees(pitch));
            poses.translate(-0.5D, -0.5D, -0.5D);
            collector.submitMovingBlock(poses, renderState, outline);
            poses.popPose();
        };
    }
}
