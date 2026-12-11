package radon.jujutsu_kaisen.client.render.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import radon.jujutsu_kaisen.block.JJKBlocks;
import radon.jujutsu_kaisen.block.entity.DomainSkyBlockEntity;
import radon.jujutsu_kaisen.client.JJKRenderTypes;
import radon.jujutsu_kaisen.client.render.domain.DomainRenderDispatcher;

public class DomainSkyBlockRenderer implements BlockEntityRenderer<DomainSkyBlockEntity, DomainSkyBlockRenderer.State> {
    private static final int FACE_SOUTH = 1 << 0;
    private static final int FACE_NORTH = 1 << 1;
    private static final int FACE_EAST = 1 << 2;
    private static final int FACE_WEST = 1 << 3;
    private static final int FACE_DOWN = 1 << 4;
    private static final int FACE_UP = 1 << 5;

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(DomainSkyBlockEntity block, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(block, state, partialTick, camera, breakProgress);
        Identifier domain = block.getDomain();
        if (domain == null) {
            state.texture = null;
            state.faceMask = 0;
            return;
        }

        BlockPos pos = block.getBlockPos();
        Level level = block.getLevel();
        BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();
        int mask = 0;

        if (camera.z > pos.getZ() + 1.0D && shouldRenderFace(level, neighborPos.setWithOffset(pos, Direction.SOUTH))) {
            mask |= FACE_SOUTH;
        }
        if (camera.z < pos.getZ() && shouldRenderFace(level, neighborPos.setWithOffset(pos, Direction.NORTH))) {
            mask |= FACE_NORTH;
        }
        if (camera.x > pos.getX() + 1.0D && shouldRenderFace(level, neighborPos.setWithOffset(pos, Direction.EAST))) {
            mask |= FACE_EAST;
        }
        if (camera.x < pos.getX() && shouldRenderFace(level, neighborPos.setWithOffset(pos, Direction.WEST))) {
            mask |= FACE_WEST;
        }
        if (camera.y < pos.getY() && shouldRenderFace(level, neighborPos.setWithOffset(pos, Direction.DOWN))) {
            mask |= FACE_DOWN;
        }
        if (camera.y > pos.getY() + 1.0D && shouldRenderFace(level, neighborPos.setWithOffset(pos, Direction.UP))) {
            mask |= FACE_UP;
        }

        if (mask == 0) {
            state.texture = null;
            state.faceMask = 0;
            return;
        }

        state.faceMask = mask;
        state.texture = DomainRenderDispatcher.getTexture(domain);
    }

    private static boolean shouldRenderFace(@Nullable Level level, BlockPos neighborPos) {
        if (level == null) return true;
        BlockState neighbor = level.getBlockState(neighborPos);
        return !neighbor.is(JJKBlocks.DOMAIN_SKY.get()) && !neighbor.isSolidRender();
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.texture == null || state.faceMask == 0) return;

        int mask = state.faceMask;
        collector.submitCustomGeometry(poses, JJKRenderTypes.skybox(state.texture),
                (pose, consumer) -> renderCube(pose.pose(), consumer, mask));
    }

    public static final class State extends BlockEntityRenderState {
        private @Nullable Identifier texture;
        private int faceMask;
    }

    private static void renderCube(Matrix4f pPose, VertexConsumer pConsumer, int faceMask) {
        if ((faceMask & FACE_SOUTH) != 0) renderFace(pPose, pConsumer, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F);
        if ((faceMask & FACE_NORTH) != 0) renderFace(pPose, pConsumer, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        if ((faceMask & FACE_EAST) != 0) renderFace(pPose, pConsumer, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F);
        if ((faceMask & FACE_WEST) != 0) renderFace(pPose, pConsumer, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F);
        if ((faceMask & FACE_DOWN) != 0) renderFace(pPose, pConsumer, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F);
        if ((faceMask & FACE_UP) != 0) renderFace(pPose, pConsumer, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F);
    }

    private static void renderFace(Matrix4f pPose, VertexConsumer pConsumer, float pX0, float pX1, float pY0, float pY1, float pZ0, float pZ1, float pZ2, float pZ3) {
        pConsumer.addVertex(pPose, pX0, pY0, pZ0);
        pConsumer.addVertex(pPose, pX1, pY0, pZ1);
        pConsumer.addVertex(pPose, pX1, pY1, pZ2);
        pConsumer.addVertex(pPose, pX0, pY1, pZ3);
    }
}
