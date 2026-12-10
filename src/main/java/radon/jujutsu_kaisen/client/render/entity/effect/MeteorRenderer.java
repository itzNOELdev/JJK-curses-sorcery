package radon.jujutsu_kaisen.client.render.entity.effect;

import com.mojang.math.Axis;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import radon.jujutsu_kaisen.block.JJKBlocks;
import radon.jujutsu_kaisen.client.render.entity.EffectRenderer;
import radon.jujutsu_kaisen.entity.effect.MeteorEntity;

public class MeteorRenderer extends EffectRenderer<MeteorEntity> {
    private static final BlockDisplayContext BLOCK_DISPLAY = BlockDisplayContext.create();
    private final BlockModelResolver blocks;

    public MeteorRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.blocks = context.getBlockModelResolver();
    }

    @Override
    protected Effect extractEffect(MeteorEntity entity, State state, float partialTick) {
        int size = entity.getSize();
        int innerSquared = (size - 1) * (size - 1);
        int outerSquared = size * size;
        float height = entity.getBbHeight();
        float angle = entity.getExplosionTime() < 10 ? (entity.getTime() + partialTick) * 15.0F : 0.0F;
        BlockModelRenderState block = new BlockModelRenderState();
        this.blocks.update(block, JJKBlocks.METEOR.get().defaultBlockState(), BLOCK_DISPLAY);

        return (poses, collector, camera) -> {
            poses.pushPose();
            poses.translate(0.0, height / 2, 0.0);
            poses.rotate(Axis.ZP.rotationDegrees(angle));
            poses.rotate(Axis.YP.rotationDegrees(angle));
            poses.translate(-0.5, -0.5, -0.5);

            for (int x = -size; x <= size; x++) {
                for (int y = -size; y <= size; y++) {
                    for (int z = -size; z <= size; z++) {
                        int distanceSquared = x * x + y * y + z * z;
                        if (distanceSquared < innerSquared || distanceSquared >= outerSquared) continue;

                        poses.pushPose();
                        poses.translate(x, y, z);
                        block.submit(poses, collector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
                        poses.popPose();
                    }
                }
            }
            poses.popPose();
        };
    }
}
