package radon.jujutsu_kaisen.client.render.domain;

import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;

public class CoffinOfTheIronMountainRenderer extends TextureDomainRenderer {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/domain/coffin_of_the_iron_mountain.png");

    @Override
    protected Identifier getTexture() {
        return TEXTURE;
    }
}
