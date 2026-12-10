package radon.jujutsu_kaisen.client.render.entity.effect;


import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.entity.effect.VolcanoEntity;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;

public class VolcanoRenderer extends GeoEntityRenderer<VolcanoEntity, EntityRenderState> {

    private static final DataTicket<String> TEXTURE_SUFFIX = DataTicket.create("jujutsu_kaisen:volcano_renderer_texture_suffix", String.class);

    private static final DataTicket<Transform> TRANSFORM = DataTicket.create("jujutsu_kaisen:volcano_renderer_transform", Transform.class);

    private record Transform(float yaw, float pitch, float height) {}
    public VolcanoRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new DefaultedEntityGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "volcano")));
    }

    @Override
    public void addRenderData(VolcanoEntity animatable, Void related, EntityRenderState state, float partialTick) {
        super.addRenderData(animatable, related, state, partialTick);
        state.addGeckolibData(TEXTURE_SUFFIX, animatable.getTime() >= VolcanoEntity.DELAY ? "_erupt" : "");
        state.addGeckolibData(TRANSFORM, new Transform(Mth.lerp(partialTick, animatable.yRotO, animatable.getYRot()), Mth.lerp(partialTick, animatable.xRotO, animatable.getXRot()), animatable.getBbHeight()));
    }

    @Override
    public void preRenderPass(RenderPassInfo<EntityRenderState> pass, SubmitNodeCollector collector) {
        super.preRenderPass(pass, collector);
        Transform data = pass.renderState().getGeckolibData(TRANSFORM);
        PoseStack poseStack = pass.poseStack();
        poseStack.translate(0.0D, data.height() / 2, 0.0D);

        poseStack.rotate(Axis.YP.rotationDegrees(360.0F - data.yaw()));
        poseStack.rotate(Axis.XP.rotationDegrees(data.pitch() + 90.0F));
    }

    @Override
    protected int getBlockLightLevel(@NotNull VolcanoEntity pEntity, @NotNull BlockPos pPos) {
        return 15;
    }

    @Override
    public @NotNull Identifier getTextureLocation(EntityRenderState state) {
        Identifier key = super.getTextureLocation(state);
        String suffix = state.getOrDefaultGeckolibData(TEXTURE_SUFFIX, "");
        return key.withPath(path -> path.replace(".png", suffix + ".png"));
    }
}