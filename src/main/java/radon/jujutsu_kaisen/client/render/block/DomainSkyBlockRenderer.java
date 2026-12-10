package radon.jujutsu_kaisen.client.render.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import radon.jujutsu_kaisen.block.entity.DomainSkyBlockEntity;
import radon.jujutsu_kaisen.client.JJKRenderTypes;
import radon.jujutsu_kaisen.client.render.domain.DomainRenderDispatcher;

public class DomainSkyBlockRenderer implements BlockEntityRenderer<DomainSkyBlockEntity, DomainSkyBlockRenderer.State> {
    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(DomainSkyBlockEntity block, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(block, state, partialTick, camera, breakProgress);
        Identifier domain = block.getDomain();
        state.texture = domain == null ? null : DomainRenderDispatcher.getTexture(domain);
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.texture == null) return;

        collector.submitCustomGeometry(poses, JJKRenderTypes.skybox(state.texture),
                (pose, consumer) -> renderCube(pose.pose(), consumer));
    }

    public static final class State extends BlockEntityRenderState {
        private @Nullable Identifier texture;
    }

    private static void renderCube(Matrix4f pPose, VertexConsumer pConsumer) {
        renderFace(pPose, pConsumer, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F);
        renderFace(pPose, pConsumer, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        renderFace(pPose, pConsumer, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F);
        renderFace(pPose, pConsumer, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F);
        renderFace(pPose, pConsumer, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F);
        renderFace(pPose, pConsumer, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F);
    }

    private static void renderFace(Matrix4f pPose, VertexConsumer pConsumer, float pX0, float pX1, float pY0, float pY1, float pZ0, float pZ1, float pZ2, float pZ3) {
        pConsumer.addVertex(pPose, pX0, pY0, pZ0);
        pConsumer.addVertex(pPose, pX1, pY0, pZ1);
        pConsumer.addVertex(pPose, pX1, pY1, pZ2);
        pConsumer.addVertex(pPose, pX0, pY1, pZ3);
    }
}
