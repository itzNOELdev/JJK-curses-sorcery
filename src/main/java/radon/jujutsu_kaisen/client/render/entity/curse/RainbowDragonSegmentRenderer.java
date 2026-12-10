package radon.jujutsu_kaisen.client.render.entity.curse;


import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import radon.jujutsu_kaisen.client.render.entity.EffectRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.entity.curse.RainbowDragonEntity;
import radon.jujutsu_kaisen.entity.curse.RainbowDragonSegmentEntity;
import com.geckolib.renderer.GeoEntityRenderer;

import java.util.HashMap;
import java.util.Map;

public class RainbowDragonSegmentRenderer extends EffectRenderer<RainbowDragonSegmentEntity> {
    private final Map<Integer, GeoEntityRenderer<RainbowDragonSegmentEntity, EntityRenderState>> renderers = new HashMap<>();
    private final RainbowDragonBodyRenderer body;

    public RainbowDragonSegmentRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);

        this.renderers.put(RainbowDragonEntity.ARMS, new RainbowDragonArmsRenderer(pContext));
        this.renderers.put(RainbowDragonEntity.LEGS, new RainbowDragonLegsRenderer(pContext));
        this.renderers.put(RainbowDragonEntity.TAIL, new RainbowDragonTailRenderer(pContext));

        this.body = new RainbowDragonBodyRenderer(pContext);
    }

    @Override
    protected Effect extractEffect(RainbowDragonSegmentEntity part, State state, float partialTick) {
        GeoEntityRenderer<RainbowDragonSegmentEntity, EntityRenderState> renderer = this.renderers.getOrDefault(part.getIndex(), this.body);
        EntityRenderState partState = renderer.createRenderState(part, partialTick);
        return (poses, collector, camera) -> renderer.submit(partState, poses, collector, camera);
    }
}
