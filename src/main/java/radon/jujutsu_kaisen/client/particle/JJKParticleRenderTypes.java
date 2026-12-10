package radon.jujutsu_kaisen.client.particle;

import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import radon.jujutsu_kaisen.JujutsuKaisen;

@EventBusSubscriber(modid = JujutsuKaisen.MOD_ID, value = Dist.CLIENT)
public final class JJKParticleRenderTypes {
    private static final RenderPipeline GLOW_PIPELINE = pipeline("particle_glow", new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE), false);
    private static final RenderPipeline ADDITIVE_PIPELINE = pipeline("particle_additive", new BlendFunction(BlendFactor.ONE, BlendFactor.ONE), true);
    private static final RenderPipeline TRANSLUCENT_PIPELINE = pipeline("particle_translucent", BlendFunction.TRANSLUCENT, false);
    private static final OitPipelineSet OIT_ADDITIVE = OitPipelineSet.builder(
            Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "particle_glow"),
            RenderPipeline.builder(RenderPipelines.OIT_PARTICLE_SNIPPET).withShaderDefine("OIT_ADDITIVE")).build();

    public static final SingleQuadParticle.Layer GLOW = new SingleQuadParticle.Layer(
            true, TextureAtlas.LOCATION_PARTICLES, GLOW_PIPELINE, OIT_ADDITIVE);
    public static final SingleQuadParticle.Layer ADDITIVE = new SingleQuadParticle.Layer(
            true, TextureAtlas.LOCATION_PARTICLES, ADDITIVE_PIPELINE, OIT_ADDITIVE);
    public static final SingleQuadParticle.Layer TRANSLUCENT = new SingleQuadParticle.Layer(
            true, TextureAtlas.LOCATION_PARTICLES, TRANSLUCENT_PIPELINE, RenderPipelines.OIT_PARTICLE);

    private JJKParticleRenderTypes() {
    }

    private static RenderPipeline pipeline(String name, BlendFunction blend, boolean writeDepth) {
        return RenderPipeline.builder(RenderPipelines.PARTICLE_SNIPPET)
                .withLocation(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "pipeline/" + name))
                .withColorTargetState(new ColorTargetState(blend))
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, writeDepth))
                .build();
    }

    @SubscribeEvent
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(GLOW_PIPELINE);
        event.registerPipeline(ADDITIVE_PIPELINE);
        event.registerPipeline(TRANSLUCENT_PIPELINE);
        event.registerOitPipelineSet(OIT_ADDITIVE);
    }
}
