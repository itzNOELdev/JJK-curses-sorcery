package radon.jujutsu_kaisen.client;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.CloudRenderer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.lifecycle.ClientStoppingEvent;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.util.GpuMesh;

import java.nio.ByteBuffer;
import java.util.Optional;
import java.util.OptionalDouble;

@EventBusSubscriber(modid = JujutsuKaisen.MOD_ID, value = Dist.CLIENT)
public final class SkyHandler {
    private static final Identifier SUN = Identifier.withDefaultNamespace("sun");
    private static final Sky SKANDHA = new Sky("skandha", 1000, 0x78A7FF, 0xFFFFFF, 0x000000);
    private static final Sky MUTUAL_LOVE = new Sky("mutual_love", 12500, 0xF8B37A, 0xAC525C, 0xFED97E);

    private static GpuMesh disc;
    private static GpuMesh sun;
    private static GpuMesh sunrise;
    private static TextureAtlasSprite sunSprite;

    private SkyHandler() {
    }

    @SubscribeEvent
    public static void onRegisterReloadListeners(AddClientReloadListenersEvent event) {
        SKANDHA.registerClouds(event);
        MUTUAL_LOVE.registerClouds(event);
    }

    @SubscribeEvent
    public static void onClientStopping(ClientStoppingEvent event) {
        SKANDHA.close();
        MUTUAL_LOVE.close();
        if (disc != null) disc.close();
        if (sun != null) sun.close();
        if (sunrise != null) sunrise.close();
    }

    public static TextureTarget getHorizonOfTheCaptivatingSkandhaTarget() {
        return SKANDHA.target;
    }

    public static TextureTarget getAuthenticMutualLoveTarget() {
        return MUTUAL_LOVE.target;
    }

    public static void render(LevelRenderState state, Matrix4fc modelView, int width, int height, boolean skandha, boolean mutualLove) {
        if (!skandha && !mutualLove) return;
        Minecraft mc = Minecraft.getInstance();
        TextureAtlas celestials = mc.getAtlasManager().getAtlasOrThrow(AtlasIds.CELESTIALS);
        prepareMeshes(celestials.getSprite(SUN));
        if (skandha) SKANDHA.render(mc, state, modelView, width, height, celestials);
        if (mutualLove) MUTUAL_LOVE.render(mc, state, modelView, width, height, celestials);
    }

    private static void prepareMeshes(TextureAtlasSprite sprite) {
        if (disc == null) {
            disc = new GpuMesh("JJK sky disc", 10, DefaultVertexFormat.POSITION, PrimitiveTopology.TRIANGLE_FAN, vertices -> {
                vertices.addVertex(0.0F, 16.0F, 0.0F);
                for (int angle = -180; angle <= 180; angle += 45) {
                    float radians = angle * Mth.DEG_TO_RAD;
                    vertices.addVertex(Mth.cos(radians) * 512.0F, 16.0F, Mth.sin(radians) * 512.0F);
                }
            });
        }
        if (sunrise == null) {
            sunrise = new GpuMesh("JJK sunrise", 18, DefaultVertexFormat.POSITION_COLOR, PrimitiveTopology.TRIANGLE_FAN, vertices -> {
                vertices.addVertex(0.0F, 100.0F, 0.0F).setColor(-1);

                for (int step = 0; step <= 16; step++) {
                    float angle = step * Mth.TWO_PI / 16;
                    float cosine = Mth.cos(angle);
                    vertices.addVertex(Mth.sin(angle) * 120.0F, cosine * 120.0F, -cosine * 40.0F).setColor(0x00FFFFFF);
                }
            });
        }
        if (sunSprite != sprite) {
            if (sun != null) sun.close();
            sun = new GpuMesh("JJK sun", 4, DefaultVertexFormat.POSITION_TEX, PrimitiveTopology.QUADS, vertices -> {
                vertices.addVertex(-30.0F, 100.0F, -30.0F).setUv(sprite.getU0(), sprite.getV0());
                vertices.addVertex(30.0F, 100.0F, -30.0F).setUv(sprite.getU1(), sprite.getV0());
                vertices.addVertex(30.0F, 100.0F, 30.0F).setUv(sprite.getU1(), sprite.getV1());
                vertices.addVertex(-30.0F, 100.0F, 30.0F).setUv(sprite.getU0(), sprite.getV1());
            });
            sunSprite = sprite;
        }
        disc.prepare();
        sun.prepare();
        sunrise.prepare();
    }

    private static final class Sky {
        private final String name;
        private final Vector3f color;
        private final int cloudColor;
        private final Vector3f sunriseColor;
        private final float angle;
        private final float cosine;
        private TextureTarget target;
        private CloudRenderer clouds;
        private GpuBuffer fog;
        private Vector4f clearColor;
        private int renderDistance = -1;
        private int cloudRange = -1;

        private Sky(String name, int time, int skyColor, int cloudColor, int sunriseColor) {
            this.name = name;
            this.color = ARGB.vector3fFromRGB24(skyColor);
            this.cloudColor = cloudColor | 0xFF000000;
            this.sunriseColor = ARGB.vector3fFromRGB24(sunriseColor);
            double day = Mth.frac(time / 24000.0 - 0.25);
            this.angle = (float) ((2.0 * day + 0.5 - Math.cos(day * Math.PI) / 2.0) / 3.0 * Mth.TWO_PI);
            this.cosine = Mth.cos(this.angle);
        }

        private void registerClouds(AddClientReloadListenersEvent event) {
            this.clouds = new CloudRenderer();
            event.addListener(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "domain_clouds/" + this.name), this.clouds);
        }

        private void updateFog(int distance, int range) {
            if (this.fog != null && this.renderDistance == distance && this.cloudRange == range) return;

            this.renderDistance = distance;
            this.cloudRange = range;
            float brightness = Mth.clamp(this.cosine * 2.0F + 0.5F, 0.0F, 1.0F);
            float falloff = 1.0F - (float) Math.pow(0.25F + 0.75F * distance / 32.0F, 0.25);
            Vector3f fogColor = new Vector3f(this.color).mul(brightness * 0.94F + 0.06F,
                    brightness * 0.94F + 0.06F, brightness * 0.91F + 0.09F).lerp(this.color, falloff);
            this.clearColor = new Vector4f(fogColor, 0.0F);

            if (this.fog != null) this.fog.close();
            try (MemoryStack stack = MemoryStack.stackPush()) {
                ByteBuffer bytes = stack.calloc(FogRenderer.FOG_UBO_SIZE);
                float blocks = distance * 16.0F;
                Std140Builder.intoBuffer(bytes).putVec4(new Vector4f(fogColor, 1.0F))
                        .putFloat(0.0F).putFloat(blocks).putFloat(blocks * 0.75F).putFloat(blocks)
                        .putFloat(blocks).putFloat(range * 16.0F);
                bytes.position(0);
                this.fog = RenderSystem.getDevice().createBuffer(() -> "JJK " + this.name + " fog", GpuBuffer.USAGE_UNIFORM, bytes);
            }
        }

        private void render(Minecraft mc, LevelRenderState state, Matrix4fc modelView, int width, int height, TextureAtlas celestials) {
            if (this.target == null) {
                this.target = new TextureTarget("JJK " + this.name + " sky", width, height, GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
            } else if (this.target.width != width || this.target.height != height) {
                this.target.resize(width, height);
            }
            CloudStatus cloudStatus = mc.options.getCloudStatus();
            int range = mc.options.cloudRange().get();
            this.updateFog(mc.options.getEffectiveRenderDistance(), range);

            if (this.clouds != null && cloudStatus != CloudStatus.OFF) {
                this.clouds.prepare(this.cloudColor, cloudStatus, 192.0F, range,
                        state.cameraRenderState.pos, state.gameTime, state.worldPartialTicks);
                RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS).resizeToRequestedIndexCount();
            }

            GpuBufferSlice previousFog = RenderSystem.getShaderFog();
            RenderSystem.setShaderFog(this.fog.slice());
            try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder()
                    .createRenderPass(() -> "JJK domain sky", this.target.getColorTextureView(), Optional.of(this.clearColor),
                            this.target.getDepthTextureView(), OptionalDouble.of(0.0))) {
                RenderSystem.bindDefaultUniforms(pass);
                pass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.SKY));
                pass.setUniform("DynamicTransforms", RenderSystem.getDynamicUniforms().writeTransform(
                        new Matrix4f(modelView), new Vector4f(this.color, 1.0F)));
                disc.draw(pass);

                if (this.cosine >= -0.4F && this.cosine <= 0.4F) {
                    float factor = this.cosine / 0.4F * 0.5F + 0.5F;
                    float alpha = Mth.square(1.0F - (1.0F - Mth.sin(factor * Mth.PI)) * 0.99F);
                    Matrix4f pose = new Matrix4f(modelView).rotateX(Mth.HALF_PI)
                            .rotateZ(Mth.sin(this.angle) < 0.0F ? 3.0F * Mth.HALF_PI : Mth.HALF_PI)
                            .scale(1.0F, 1.0F, alpha);
                    pass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.SUNRISE_SUNSET));
                    pass.setUniform("DynamicTransforms", RenderSystem.getDynamicUniforms().writeTransform(pose, new Vector4f(this.sunriseColor, alpha)));
                    sunrise.draw(pass);
                }

                pass.setPipeline(RenderSystem.getCompiledPipeline(JJKShaders.DOMAIN_SUN));
                Matrix4f sunPose = new Matrix4f(modelView).rotateY(-Mth.HALF_PI).rotateX(this.angle);
                pass.setUniform("DynamicTransforms", RenderSystem.getDynamicUniforms().writeTransform(sunPose));
                pass.setUniform("Sampler0", celestials.getTextureView(), celestials.getSampler());
                sun.draw(pass);

                if (this.clouds != null && cloudStatus != CloudStatus.OFF) {
                    var modelViewStack = RenderSystem.getModelViewStack();
                    modelViewStack.pushMatrix();
                    try {
                        modelViewStack.set(modelView);
                        this.clouds.render(cloudStatus, pass);
                    } finally {
                        modelViewStack.popMatrix();
                    }
                }
            } finally {
                RenderSystem.setShaderFog(previousFog);
                if (this.clouds != null && cloudStatus != CloudStatus.OFF) this.clouds.endFrame();
            }
        }

        private void close() {
            if (this.target != null) this.target.destroyBuffers();
            if (this.clouds != null) this.clouds.close();
            if (this.fog != null) this.fog.close();
        }
    }
}
