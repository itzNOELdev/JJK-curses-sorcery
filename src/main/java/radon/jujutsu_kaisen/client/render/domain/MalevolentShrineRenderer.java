package radon.jujutsu_kaisen.client.render.domain;

import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;

public class MalevolentShrineRenderer extends TextureDomainRenderer {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/domain/malevolent_shrine.png");

    @Override
    protected Identifier getTexture() {
        return TEXTURE;
    }
}
