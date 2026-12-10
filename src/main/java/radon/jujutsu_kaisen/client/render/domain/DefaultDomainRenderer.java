package radon.jujutsu_kaisen.client.render.domain;

import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.Identifier;

public class DefaultDomainRenderer extends TextureDomainRenderer {
    @Override
    protected Identifier getTexture() {
        return MissingTextureAtlasSprite.getLocation();
    }
}
