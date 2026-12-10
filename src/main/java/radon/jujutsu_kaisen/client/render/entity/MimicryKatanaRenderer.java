package radon.jujutsu_kaisen.client.render.entity;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import radon.jujutsu_kaisen.client.render.entity.EffectRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.entity.MimicryKatanaEntity;

public class MimicryKatanaRenderer extends EffectRenderer<MimicryKatanaEntity> {
    private final ItemModelResolver renderer;

    public MimicryKatanaRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);

        this.renderer = pContext.getItemModelResolver();
    }

    @Override
    protected Effect extractEffect(MimicryKatanaEntity pEntity, State state, float pPartialTick) {
        ItemStackRenderState item = new ItemStackRenderState();
        this.renderer.updateForNonLiving(item, pEntity.getItem().getDefaultInstance(), ItemDisplayContext.GROUND, pEntity);
        float height = pEntity.getBbHeight();
        float yaw = Mth.lerp(pPartialTick, pEntity.yRotO, pEntity.getYRot());
        float pitch = Mth.lerp(pPartialTick, pEntity.xRotO, pEntity.getXRot());
        int light = state.lightCoords;
        int outline = state.outlineColor;
        return (pPoseStack, collector, camera) -> {
            pPoseStack.pushPose();
            pPoseStack.translate(0.0F, height / 2, 0.0F);
            pPoseStack.rotate(Axis.YP.rotationDegrees(yaw));
            pPoseStack.rotate(Axis.XP.rotationDegrees(180.0F - pitch));
            item.submit(pPoseStack, collector, light, OverlayTexture.NO_OVERLAY, outline);
            pPoseStack.popPose();
        };
    }

}
