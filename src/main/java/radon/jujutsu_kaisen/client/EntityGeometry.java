package radon.jujutsu_kaisen.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.neoforged.neoforge.client.ClientHooks;
import org.jetbrains.annotations.Nullable;

public final class EntityGeometry {
    private EntityGeometry() {}

    public static @Nullable Identifier texture(RenderType type) {
        var binding = type.state.textures.get("Sampler0");
        return binding == null ? null : binding.location();
    }

    public static void submitFaded(FakeEntityRenderer.Snapshot snapshot, PoseStack poses, SubmitNodeCollector collector,
                                   CameraRenderState camera, float opacity) {
        if (opacity <= 0.0F) return;
        if (opacity >= 1.0F) {
            snapshot.submit(poses, collector, camera);
            return;
        }

        forEach(snapshot, poses, camera, (type, draw) -> {
            Identifier texture = texture(type);
            if (texture == null || type.primitiveTopology() != PrimitiveTopology.QUADS) return;
            RenderType faded = type.hasBlending() ? type
                    : type.format() == DefaultVertexFormat.ENTITY ? RenderTypes.entityTranslucent(texture, false)
                    : RenderTypes.itemTranslucent(texture);
            collector.submitCustomGeometry(new PoseStack(), faded, (pose, vertices) -> draw.accept(new Fade(vertices, opacity)));
        });
    }

    public static void forEach(FakeEntityRenderer.Snapshot snapshot, PoseStack poses, CameraRenderState camera,
                               BiConsumer<RenderType, java.util.function.Consumer<VertexConsumer>> output) {
        SubmitNodeStorage storage = new SubmitNodeStorage();
        snapshot.submit(poses, storage, camera);
        storage.drainPhases(phase -> phase.sortInto((node, ordered) -> {
            if (node instanceof ModelFeatureRenderer.Submit<?> model && !model.renderType().isOutline()) {
                output.accept(model.renderType(), vertices -> renderModel(model, vertices));
            } else if (node instanceof CustomFeatureRenderer.Submit geometry && !geometry.renderType().isOutline()) {
                output.accept(geometry.renderType(), vertices -> geometry.customGeometryRenderer().render(geometry.pose(), vertices));
            } else if (node instanceof ItemFeatureRenderer.Submit item && item.outlineColor() == 0) {
                for (var quad : item.quads()) {
                    var material = quad.materialInfo();
                    int tint = material.tintIndex();
                    output.accept(material.itemRenderType(), vertices -> {
                        QuadInstance instance = new QuadInstance();
                        instance.setColor(material.isTinted() && tint >= 0 && tint < item.tintLayers().length ? item.tintLayers()[tint] : -1);
                        instance.setLightCoords(item.lightCoords());
                        instance.setOverlayCoords(item.overlayCoords());
                        vertices.putBakedQuad(item.pose(), quad, instance);
                    });
                }
            }
        }));
    }

    private static <S> void renderModel(ModelFeatureRenderer.Submit<S> submission, VertexConsumer vertices) {
        PoseStack poses = new PoseStack();
        poses.last().set(submission.pose());
        var model = submission.model();
        model.setupAnim(submission.state());
        var visibility = ClientHooks.updateModelVisibility(model, submission.state());
        try {
            VertexConsumer buffer = submission.uvMapping() == null ? vertices : submission.uvMapping().wrap(vertices);
            model.renderToBuffer(poses, buffer, submission.lightCoords(), submission.overlayCoords(), submission.tintedColor());
        } finally {
            ClientHooks.resetVisibility(visibility);
        }
    }

    private record Fade(VertexConsumer output, float alpha) implements VertexConsumer {
        @Override public VertexConsumer addVertex(float x, float y, float z) { output.addVertex(x, y, z); return this; }
        @Override public VertexConsumer setColor(int r, int g, int b, int a) { output.setColor(r, g, b, Math.round(a * alpha)); return this; }
        @Override public VertexConsumer setColor(int color) { output.setColor(ARGB.multiplyAlpha(color, alpha)); return this; }
        @Override public VertexConsumer setUv(float u, float v) { output.setUv(u, v); return this; }
        @Override public VertexConsumer setUv1(int u, int v) { output.setUv1(u, v); return this; }
        @Override public VertexConsumer setUv2(int u, int v) { output.setUv2(u, v); return this; }
        @Override public VertexConsumer setUv3(float u, float v) { output.setUv3(u, v); return this; }
        @Override public VertexConsumer setNormal(float x, float y, float z) { output.setNormal(x, y, z); return this; }
        @Override public VertexConsumer setLineWidth(float width) { output.setLineWidth(width); return this; }
    }
}
