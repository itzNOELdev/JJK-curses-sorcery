package radon.jujutsu_kaisen.client.render.domain;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.renderpearl.api.commands.RenderPass;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.client.JJKShaders;

public abstract class SkyDomainRenderer extends DomainRenderer {
    @Override
    protected final java.util.function.Consumer<RenderPass> prepareBackground() {
        TextureTarget target = this.getTarget();
        return pass -> {
            if (target != null) {
                draw(pass, JJKShaders.DOMAIN_SKY, target.getColorTextureView(), framebufferSampler());
            }
        };
    }

    protected abstract @Nullable TextureTarget getTarget();
}
