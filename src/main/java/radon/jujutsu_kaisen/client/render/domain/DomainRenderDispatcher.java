package radon.jujutsu_kaisen.client.render.domain;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.lifecycle.ClientStoppingEvent;
import org.joml.Matrix4fc;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.SkyHandler;
import radon.jujutsu_kaisen.ability.registry.JJKAbilities;

import java.util.Map;

@EventBusSubscriber(modid = JujutsuKaisen.MOD_ID, value = Dist.CLIENT)
public final class DomainRenderDispatcher {
    private static final Map<Identifier, Background> BACKGROUNDS = Map.of(
            JJKAbilities.UNLIMITED_VOID.getId(), new Background("unlimited_void", new UnlimitedVoidRenderer()),
            JJKAbilities.MALEVOLENT_SHRINE.getId(), new Background("malevolent_shrine", new MalevolentShrineRenderer()),
            JJKAbilities.AUTHENTIC_MUTUAL_LOVE.getId(), new Background("authentic_mutual_love", new AuthenticMutualLoveRenderer()),
            JJKAbilities.COFFIN_OF_THE_IRON_MOUNTAIN.getId(), new Background("coffin_of_the_iron_mountain", new CoffinOfTheIronMountainRenderer()),
            JJKAbilities.HORIZON_OF_THE_CAPTIVATING_SKANDHA.getId(), new Background("horizon_of_the_captivating_skandha", new HorizonOfTheCaptivatingSkandhaRenderer()));
    private static final Background FALLBACK = new Background("fallback", new DefaultDomainRenderer());

    private DomainRenderDispatcher() {
    }

    public static Identifier getTexture(Identifier domain) {
        Background background = BACKGROUNDS.getOrDefault(domain, FALLBACK);
        background.requested = true;
        return background.target == null ? null : background.textureId;
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent.AfterLevel event) {
        var target = Minecraft.getInstance().gameRenderer.mainRenderTarget();
        if (target.width <= 0 || target.height <= 0) return;
        SkyHandler.render(event.getLevelRenderState(), event.getModelViewMatrix(), target.width, target.height,
                BACKGROUNDS.get(JJKAbilities.HORIZON_OF_THE_CAPTIVATING_SKANDHA.getId()).requested,
                BACKGROUNDS.get(JJKAbilities.AUTHENTIC_MUTUAL_LOVE.getId()).requested);

        for (Background background : BACKGROUNDS.values()) {
            background.update(target.width, target.height, event.getModelViewMatrix());
        }
        FALLBACK.update(target.width, target.height, event.getModelViewMatrix());
    }

    @SubscribeEvent
    public static void onClientStopping(ClientStoppingEvent event) {
        BACKGROUNDS.values().forEach(Background::release);
        FALLBACK.release();
        DomainRenderer.closeMesh();
    }

    private static final class Background {
        private final Identifier textureId;
        private final DomainRenderer renderer;
        private TextureTarget target;
        private boolean requested;

        private Background(String name, DomainRenderer renderer) {
            this.textureId = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "dynamic/domain/" + name);
            this.renderer = renderer;
        }

        private void update(int width, int height, Matrix4fc modelView) {
            if (!this.requested) return;
            this.requested = false;
            if (this.target == null || this.target.width != width || this.target.height != height) {
                var textures = Minecraft.getInstance().getTextureManager();
                TextureTarget replacement = new TextureTarget(this.textureId.toString(), width, height, GpuFormat.RGBA8_UNORM, null);
                textures.register(this.textureId, new TargetTexture(replacement));
                this.target = replacement;
            }
            this.renderer.render(this.target, modelView);
        }

        private void release() {
            if (this.target != null) {
                Minecraft.getInstance().getTextureManager().release(this.textureId);
                this.target = null;
            }
        }
    }

    private static final class TargetTexture extends AbstractTexture {
        private final TextureTarget target;

        private TargetTexture(TextureTarget target) {
            this.target = target;
            this.texture = target.getColorTexture();
            this.textureView = target.getColorTextureView();
            this.sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
        }

        @Override
        public void close() {
            this.target.destroyBuffers();
            this.texture = null;
            this.textureView = null;
        }
    }
}
