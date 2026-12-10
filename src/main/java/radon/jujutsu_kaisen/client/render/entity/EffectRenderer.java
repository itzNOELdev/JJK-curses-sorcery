package radon.jujutsu_kaisen.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

public abstract class EffectRenderer<T extends Entity> extends EntityRenderer<T, EffectRenderer.State> {
    protected EffectRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    protected abstract @Nullable Effect extractEffect(T entity, State state, float partialTick);

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.effect = this.extractEffect(entity, state, partialTick);
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.effect != null) {
            state.effect.submit(poses, collector, camera);
        }
    }

    @FunctionalInterface
    protected interface Effect {
        void submit(PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera);
    }

    public static final class State extends EntityRenderState {
        private @Nullable Effect effect;
    }
}
