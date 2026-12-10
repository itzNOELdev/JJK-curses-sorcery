package radon.jujutsu_kaisen.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.LivingEntity;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.event.TransformationHandler;
import radon.jujutsu_kaisen.client.visual.ClientVisualHandler;
import radon.jujutsu_kaisen.client.visual.JJKOverlays;
import radon.jujutsu_kaisen.client.visual.base.IOverlay;

public class JJKOverlayLayer<M extends PlayerModel> extends RenderLayer<AvatarRenderState, M> {
    private static final ContextKey<List<IOverlay.Submission>> OVERLAYS = new ContextKey<>(
            Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "overlays"));
    private final Function<AvatarRenderState, Identifier> texture;

    public JJKOverlayLayer(RenderLayerParent<AvatarRenderState, M> renderer, Function<AvatarRenderState, Identifier> texture) {
        super(renderer);
        this.texture = texture;
    }

    public static void extract(LivingEntity entity, AvatarRenderState state) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || entity.isInvisibleTo(minecraft.player)) return;
        ClientVisualHandler.ClientData client = ClientVisualHandler.get(entity);
        if (client == null) return;

        List<IOverlay.Submission> overlays = new ArrayList<>();
        for (IOverlay overlay : JJKOverlays.OVERLAYS) {
            if (overlay.isValid(entity, client)) overlays.add(overlay.extract(entity, client));
        }
        if (!overlays.isEmpty()) state.setRenderData(OVERLAYS, overlays);
    }

    @Override
    public void submit(PoseStack poses, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
        TransformationHandler.submit(poses, collector, state);
        List<IOverlay.Submission> overlays = state.getRenderData(OVERLAYS);
        if (overlays == null) return;
        Identifier skin = this.texture.apply(state);
        for (IOverlay.Submission overlay : overlays) {
            overlay.submit(state, skin, this.getParentModel(), poses, collector, light);
        }
    }
}
