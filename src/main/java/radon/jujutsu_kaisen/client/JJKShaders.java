package radon.jujutsu_kaisen.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import radon.jujutsu_kaisen.JujutsuKaisen;

@EventBusSubscriber(modid = JujutsuKaisen.MOD_ID, value = Dist.CLIENT)
public final class JJKShaders {
    private static final Identifier SKY_SHADER = id("core/sky");
    private static final Identifier TEXTURED_SHADER = Identifier.withDefaultNamespace("core/position_tex");
    public static final RenderPipeline SKYBOX = textured("skybox", SKY_SHADER, DefaultVertexFormat.POSITION)
            .withDepthStencilState(DepthStencilState.DEFAULT).build();
    public static final RenderPipeline DOMAIN_SKY = textured("domain_sky", SKY_SHADER, DefaultVertexFormat.POSITION_TEX).build();
    public static final RenderPipeline DOMAIN_TEXTURE = textured("domain_texture", TEXTURED_SHADER, DefaultVertexFormat.POSITION_TEX).build();
    public static final RenderPipeline DOMAIN_SUN = textured("domain_sun", TEXTURED_SHADER, DefaultVertexFormat.POSITION_TEX)
            .withColorTargetState(new ColorTargetState(BlendFunction.OVERLAY)).build();
    public static final RenderPipeline DOMAIN_LAYER = textured("domain_layer", TEXTURED_SHADER, DefaultVertexFormat.POSITION_TEX)
            .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING)).build();

    private JJKShaders() {
    }

    private static RenderPipeline.Builder textured(String name, Identifier shader, VertexFormat format) {
        return RenderPipeline.builder()
                .withLocation(id("pipeline/" + name))
                .withVertexShader(shader)
                .withFragmentShader(shader)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withColorTargetState(ColorTargetState.DEFAULT)
                .withVertexBinding(0, format)
                .withPrimitiveTopology(PrimitiveTopology.QUADS);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, path);
    }

    @SubscribeEvent
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(SKYBOX);
        event.registerPipeline(DOMAIN_SKY);
        event.registerPipeline(DOMAIN_TEXTURE);
        event.registerPipeline(DOMAIN_LAYER);
        event.registerPipeline(DOMAIN_SUN);
    }
}
