package radon.jujutsu_kaisen.client;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import radon.jujutsu_kaisen.JujutsuKaisen;

import java.util.function.Function;

@EventBusSubscriber(modid = JujutsuKaisen.MOD_ID, value = Dist.CLIENT)
public final class JJKRenderTypes {
    private static final RenderPipeline ENERGY = RenderPipeline.builder(RenderPipelines.BEACON_BEAM_SNIPPET)
            .withLocation(id("pipeline/energy"))
            .withColorTargetState(new ColorTargetState(BlendFunction.ADDITIVE))
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .withCull(false)
            .build();
    private static final OitPipelineSet OIT_ENERGY = OitPipelineSet.builder(id("energy"),
            RenderPipeline.builder(RenderPipelines.BEACON_BEAM_SNIPPET)
                    .withShaderDefine("OIT_ADDITIVE")
                    .withCull(false)).build();
    private static final RenderPipeline SPIDERWEB = RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
            .withLocation(id("pipeline/spiderweb"))
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .build();
    private static final OitPipelineSet OIT_SPIDERWEB = OitPipelineSet.builder(id("spiderweb"),
            RenderPipeline.builder(RenderPipelines.OIT_DEBUG_FILLED_SNIPPET)
                    .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)).build();

    private static final Function<Identifier, RenderType> GLOW_TYPE = Util.memoize(texture ->
            RenderType.create("jjk_glow", RenderSetup.builder(RenderPipelines.ENERGY_SWIRL)
                    .setOitPipelines(RenderPipelines.OIT_ENERGY_SWIRL)
                    .withTexture("Sampler0", texture)
                    .createRenderSetup()));
    private static final Function<Identifier, RenderType> ENERGY_TYPE = Util.memoize(texture ->
            RenderType.create("jjk_energy", RenderSetup.builder(ENERGY)
                    .setOitPipelines(OIT_ENERGY)
                    .withTexture("Sampler0", texture)
                    .affectsCrumbling()
                    .sortOnUpload()
                    .createRenderSetup()));
    private static final RenderType SPIDERWEB_TYPE = RenderType.create("jjk_spiderweb", RenderSetup.builder(SPIDERWEB)
            .setOitPipelines(OIT_SPIDERWEB)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .createRenderSetup());
    private static final Function<Identifier, RenderType> SKYBOX_TYPE = Util.memoize(texture ->
            RenderType.create("jjk_skybox", RenderSetup.builder(JJKShaders.SKYBOX)
                    .withTexture("Sampler0", texture)
                    .createRenderSetup()));

    private JJKRenderTypes() {
    }

    @SubscribeEvent
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(ENERGY);
        event.registerPipeline(SPIDERWEB);
        event.registerOitPipelineSet(OIT_ENERGY);
        event.registerOitPipelineSet(OIT_SPIDERWEB);
    }

    public static RenderType glow(Identifier texture) {
        return GLOW_TYPE.apply(texture);
    }

    public static RenderType energy(Identifier texture) {
        return ENERGY_TYPE.apply(texture);
    }

    public static RenderType eyes(Identifier texture) {
        return RenderTypes.eyes(texture);
    }

    public static RenderType lightning() {
        return RenderTypes.lightning();
    }

    public static RenderType skybox(Identifier texture) {
        return SKYBOX_TYPE.apply(texture);
    }

    public static RenderType spiderweb() {
        return SPIDERWEB_TYPE;
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, path);
    }
}
