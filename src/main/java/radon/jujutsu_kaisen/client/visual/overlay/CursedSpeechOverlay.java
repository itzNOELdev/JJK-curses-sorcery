package radon.jujutsu_kaisen.client.visual.overlay;


import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.visual.ClientVisualHandler;
import radon.jujutsu_kaisen.client.visual.base.IOverlay;
import radon.jujutsu_kaisen.cursed_technique.registry.JJKCursedTechniques;

public class CursedSpeechOverlay implements IOverlay {
    private static final RenderType CURSED_SPEECH = RenderTypes.entityCutout(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/overlay/cursed_speech.png"));

    @Override
    public boolean isValid(LivingEntity entity, ClientVisualHandler.ClientData client) {
        return client.techniques.contains(JJKCursedTechniques.CURSED_SPEECH.get());
    }

    @Override
    public Submission extract(LivingEntity entity, ClientVisualHandler.ClientData client) {
        return (state, texture, model, poses, collector, light) -> collector.submitModel(
                model, state, poses, CURSED_SPEECH, light, OverlayTexture.NO_OVERLAY, 0);
    }
}
