package radon.jujutsu_kaisen.client.render.domain;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import radon.jujutsu_kaisen.client.JJKShaders;
import radon.jujutsu_kaisen.client.util.GpuMesh;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

public abstract class DomainRenderer {
    private static GpuMesh cube;
    private final List<DomainRenderLayer> layers = new ArrayList<>();

    protected void addLayer(DomainRenderLayer layer) {
        this.layers.add(layer);
    }

    protected abstract java.util.function.Consumer<RenderPass> prepareBackground();

    protected static void draw(RenderPass pass, RenderPipeline pipeline, GpuTextureView texture, GpuSampler sampler) {
        pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline));
        pass.setUniform("Sampler0", texture, sampler);
        cube.draw(pass);
    }

    protected static void draw(RenderPass pass, RenderPipeline pipeline, AbstractTexture texture) {
        draw(pass, pipeline, texture.getTextureView(), texture.getSampler());
    }

    protected static GpuSampler framebufferSampler() {
        return RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
    }

    public final void render(TextureTarget target, Matrix4fc modelView) {
        if (cube == null) {
            cube = new GpuMesh("JJK domain cube", 24, DefaultVertexFormat.POSITION_TEX,
                    PrimitiveTopology.QUADS, DomainRenderer::buildCube);
        }
        cube.prepare();
        var drawBackground = this.prepareBackground();
        var textureManager = Minecraft.getInstance().getTextureManager();
        var layerTextures = this.layers.stream().map(layer -> textureManager.getTexture(layer.getTexture())).toList();

        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder()
                .createRenderPass(() -> "JJK domain background", target.getColorTextureView(),
                        Optional.of(new Vector4f()), null, OptionalDouble.empty())) {
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", RenderSystem.getDynamicUniforms().writeTransform(new org.joml.Matrix4f(modelView)));
            drawBackground.accept(pass);
            for (AbstractTexture texture : layerTextures) {
                draw(pass, JJKShaders.DOMAIN_LAYER, texture);
            }
        }
    }

    static void closeMesh() {
        if (cube != null) {
            cube.close();
            cube = null;
        }
    }

    private static void buildCube(BufferBuilder builder) {
        // Bottom
        builder.addVertex(-100.0F, -100.0F, -100.0F)
                .setUv(0.0F, 0.0F);
        builder.addVertex(-100.0F, -100.0F, 100.0F)
                .setUv(0.0F, 0.5F);
        builder.addVertex(100.0F, -100.0F, 100.0F)
                .setUv(1.0F / 3.0F, 0.5F);
        builder.addVertex(100.0F, -100.0F, -100.0F)
                .setUv(1.0F / 3.0F, 0.0F);

        // Top
        builder.addVertex(-100.0F, 100.0F, 100.0F)
                .setUv(1.0F / 3.0F, 0.0F);
        builder.addVertex(-100.0F, 100.0F, -100.0F)
                .setUv(1.0F / 3.0F, 0.5F);
        builder.addVertex(100.0F, 100.0F, -100.0F)
                .setUv(2.0F / 3.0F, 0.5F);
        builder.addVertex(100.0F, 100.0F, 100.0F)
                .setUv(2.0F / 3.0F, 0.0F);

        // Back
        builder.addVertex(-100.0F, 100.0F, 100.0F)
                .setUv(2.0F / 3.0F, 0.0F);
        builder.addVertex(-100.0F, -100.0F, 100.0F)
                .setUv(2.0F / 3.0F, 0.5F);
        builder.addVertex(-100.0F, -100.0F, -100.0F)
                .setUv(1.0F, 0.5F);
        builder.addVertex(-100.0F, 100.0F, -100.0F)
                .setUv(1.0F, 0.0F);

        // Front
        builder.addVertex(100.0F, 100.0F, -100.0F)
                .setUv(0.0F, 0.5F);
        builder.addVertex(100.0F, -100.0F, -100.0F)
                .setUv(0.0F, 1.0F);
        builder.addVertex(100.0F, -100.0F, 100.0F)
                .setUv(1.0F / 3.0F, 1.0F);
        builder.addVertex(100.0F, 100.0F, 100.0F)
                .setUv(1.0F / 3.0F, 0.5F);

        // Left
        builder.addVertex(-100.0F, 100.0F, -100.0F)
                .setUv(1.0F / 3.0F, 0.5F);
        builder.addVertex(-100.0F, -100.0F, -100.0F)
                .setUv(1.0F / 3.0F, 1.0F);
        builder.addVertex(100.0F, -100.0F, -100.0F)
                .setUv(2.0F / 3.0F, 1.0F);
        builder.addVertex(100.0F, 100.0F, -100.0F)
                .setUv(2.0F / 3.0F, 0.5F);

        // Right
        builder.addVertex(100.0F, 100.0F, 100.0F)
                .setUv(2.0F / 3.0F, 0.5F);
        builder.addVertex(100.0F, -100.0F, 100.0F)
                .setUv(2.0F / 3.0F, 1.0F);
        builder.addVertex(-100.0F, -100.0F, 100.0F)
                .setUv(1.0F, 1.0F);
        builder.addVertex(-100.0F, 100.0F, 100.0F)
                .setUv(1.0F, 0.5F);
    }
}
