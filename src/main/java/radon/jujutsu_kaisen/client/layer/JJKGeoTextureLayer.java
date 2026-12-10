package radon.jujutsu_kaisen.client.layer;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

abstract class JJKGeoTextureLayer<T extends Entity & GeoAnimatable> extends GeoRenderLayer<T, Void, EntityRenderState> {
    private final DataTicket<Identifier> textureTicket;
    private final Function<Identifier, RenderType> renderType;
    private final boolean fullBright;

    protected JJKGeoTextureLayer(GeoRenderer<T, Void, EntityRenderState> renderer, String name,
                                 Function<Identifier, RenderType> renderType, boolean fullBright) {
        super(renderer);
        this.textureTicket = DataTicket.create("jujutsu_kaisen:" + name, Identifier.class);
        this.renderType = renderType;
        this.fullBright = fullBright;
    }

    protected abstract @Nullable Identifier texture(T entity);

    @Override
    public void addRenderData(T entity, @Nullable Void related, EntityRenderState state, float partialTick) {
        var player = Minecraft.getInstance().player;
        if (player == null || entity.isInvisibleTo(player)) return;

        Identifier texture = this.texture(entity);
        if (texture != null) {
            state.addGeckolibData(this.textureTicket, texture);
        }
    }

    @Override
    public void submitRenderTask(RenderPassInfo<EntityRenderState> pass, SubmitNodeCollector collector) {
        Identifier texture = pass.renderState().getGeckolibData(this.textureTicket);
        if (texture == null || !pass.willRender() || pass.model().isMissingno()) return;

        int light = this.fullBright ? LightCoordsUtil.FULL_SKY : pass.packedLight();
        collector.order(1).submitCustomGeometry(pass.poseStack(), this.renderType.apply(texture), (pose, vertices) -> {
            PoseStack poses = pass.poseStack();
            poses.pushPose();
            try {
                poses.last().set(pose);
                pass.renderPosed(() -> pass.model().render(pass, vertices, light, OverlayTexture.NO_OVERLAY, -1));
            } finally {
                poses.popPose();
            }
        });
    }
}
