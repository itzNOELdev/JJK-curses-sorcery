package radon.jujutsu_kaisen.client.visual.base;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import radon.jujutsu_kaisen.client.visual.ClientVisualHandler;

public interface IOverlay {
    boolean isValid(LivingEntity entity, ClientVisualHandler.ClientData client);

    Submission extract(LivingEntity entity, ClientVisualHandler.ClientData client);

    @FunctionalInterface
    interface Submission {
        void submit(AvatarRenderState state, Identifier texture, PlayerModel model, PoseStack poses, SubmitNodeCollector collector, int light);
    }
}
