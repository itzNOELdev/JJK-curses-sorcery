package radon.jujutsu_kaisen.client.render.entity;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import radon.jujutsu_kaisen.client.render.entity.EffectRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.entity.NyoiStaffEntity;

public class NyoiStaffRenderer extends EffectRenderer<NyoiStaffEntity> {
    private final ItemModelResolver renderer;

    public NyoiStaffRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);

        this.renderer = pContext.getItemModelResolver();
    }

    @Override
    protected Effect extractEffect(NyoiStaffEntity pEntity, State state, float pPartialTick) {
        ItemStackRenderState item = new ItemStackRenderState();
        this.renderer.updateForNonLiving(item, pEntity.getItem(), ItemDisplayContext.GROUND, pEntity);
        float height = pEntity.getBbHeight();
        int light = state.lightCoords;
        int outline = state.outlineColor;
        return (pPoseStack, collector, camera) -> {
            pPoseStack.pushPose();
            pPoseStack.translate(0.0F, height / 2, 0.0F);
            pPoseStack.rotate(Axis.YP.rotationDegrees(180.0F));
            item.submit(pPoseStack, collector, light, OverlayTexture.NO_OVERLAY, outline);
            pPoseStack.popPose();
        };
    }

}
