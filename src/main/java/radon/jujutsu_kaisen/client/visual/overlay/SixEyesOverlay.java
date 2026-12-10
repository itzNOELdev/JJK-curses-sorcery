package radon.jujutsu_kaisen.client.visual.overlay;


import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.JJKRenderTypes;
import radon.jujutsu_kaisen.client.visual.ClientVisualHandler;
import radon.jujutsu_kaisen.client.visual.base.IOverlay;
import radon.jujutsu_kaisen.data.sorcerer.Trait;

public class SixEyesOverlay implements IOverlay {
    private static final RenderType SIX_EYES = JJKRenderTypes.eyes(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/overlay/six_eyes.png"));

    @Override
    public boolean isValid(LivingEntity entity, ClientVisualHandler.ClientData client) {
        return client.traits.contains(Trait.SIX_EYES);
    }

    @Override
    public Submission extract(LivingEntity entity, ClientVisualHandler.ClientData client) {
        return (state, texture, model, poses, collector, light) -> collector.submitModel(
                model, state, poses, SIX_EYES, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
    }
}
