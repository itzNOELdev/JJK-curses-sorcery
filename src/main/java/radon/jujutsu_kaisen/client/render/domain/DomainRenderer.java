package radon.jujutsu_kaisen.client.render.domain;


import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector2f;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.util.RenderUtil;

import java.util.ArrayList;
import java.util.List;

public abstract class DomainRenderer {
    private final List<DomainRenderLayer> layers = new ArrayList<>();

    public List<DomainRenderLayer> getLayers() {
        return this.layers;
    }

    protected void addLayer(DomainRenderLayer layer) {
        this.layers.add(layer);
    }

    public void render(Matrix4f modelViewMatrix, Matrix4f projectionMatrix) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);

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

        RenderUtil.drawWithShader(modelViewMatrix, projectionMatrix, builder.buildOrThrow());
    }
}
