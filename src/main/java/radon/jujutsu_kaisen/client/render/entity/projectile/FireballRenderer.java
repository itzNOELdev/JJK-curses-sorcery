package radon.jujutsu_kaisen.client.render.entity.projectile;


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
import radon.jujutsu_kaisen.entity.projectile.FireballProjectile;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;

public class FireballRenderer extends GeoEntityRenderer<FireballProjectile, EntityRenderState> {

    private static final DataTicket<Transform> TRANSFORM = DataTicket.create("jujutsu_kaisen:fireball_renderer_transform", Transform.class);

    private record Transform(float yaw, float pitch, float height) {}
    public FireballRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new DefaultedEntityGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "fireball")));
    }

    @Override
    public void addRenderData(FireballProjectile animatable, Void related, EntityRenderState state, float partialTick) {
        super.addRenderData(animatable, related, state, partialTick);
        state.addGeckolibData(TRANSFORM, new Transform(Mth.lerp(partialTick, animatable.yRotO, animatable.getYRot()), Mth.lerp(partialTick, animatable.xRotO, animatable.getXRot()), animatable.getBbHeight()));
    }

    @Override
    public void preRenderPass(RenderPassInfo<EntityRenderState> pass, SubmitNodeCollector collector) {
        super.preRenderPass(pass, collector);
        Transform data = pass.renderState().getGeckolibData(TRANSFORM);
        PoseStack poseStack = pass.poseStack();
        poseStack.translate(0.0F, data.height() / 2, 0.0F);


        poseStack.rotate(Axis.YN.rotationDegrees(data.yaw()));
        poseStack.rotate(Axis.XP.rotationDegrees(data.pitch()));
    }

    @Override
    protected int getBlockLightLevel(@NotNull FireballProjectile pEntity, @NotNull BlockPos pPos) {
        return 15;
    }
}
