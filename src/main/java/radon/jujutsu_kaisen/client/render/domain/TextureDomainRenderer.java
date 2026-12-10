package radon.jujutsu_kaisen.client.render.domain;

import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.client.JJKShaders;

public abstract class TextureDomainRenderer extends DomainRenderer {
    @Override
    protected final java.util.function.Consumer<RenderPass> prepareBackground() {
        var texture = Minecraft.getInstance().getTextureManager().getTexture(this.getTexture());
        return pass -> draw(pass, JJKShaders.DOMAIN_TEXTURE, texture);
    }

    protected abstract Identifier getTexture();
}
