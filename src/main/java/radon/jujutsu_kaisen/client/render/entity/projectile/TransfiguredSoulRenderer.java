package radon.jujutsu_kaisen.client.render.entity.projectile;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import radon.jujutsu_kaisen.client.render.entity.EffectRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.entity.projectile.TransfiguredSoulProjectile;
import radon.jujutsu_kaisen.item.registry.JJKItems;

public class TransfiguredSoulRenderer extends EffectRenderer<TransfiguredSoulProjectile> {
    private final ItemModelResolver itemRenderer;

    public TransfiguredSoulRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);

        this.itemRenderer = pContext.getItemModelResolver();
    }

    @Override
    protected Effect extractEffect(TransfiguredSoulProjectile pEntity, State state, float pPartialTick) {
        ItemStackRenderState item = new ItemStackRenderState();
        this.itemRenderer.updateForNonLiving(item, JJKItems.TRANSFIGURED_SOUL.get().getDefaultInstance(), ItemDisplayContext.GROUND, pEntity);
        float height = pEntity.getBbHeight();
        float yaw = Mth.lerp(pPartialTick, pEntity.yRotO, pEntity.getYRot());
        float pitch = Mth.lerp(pPartialTick, pEntity.xRotO, pEntity.getXRot());
        int light = state.lightCoords;
        int outline = state.outlineColor;
        return (pPoseStack, collector, camera) -> {
            pPoseStack.pushPose();
            pPoseStack.translate(0.0F, height * 0.75F, 0.0F);
            pPoseStack.rotate(Axis.YN.rotationDegrees(yaw + 90.0F));
            pPoseStack.rotate(Axis.ZP.rotationDegrees(135.0F - pitch));
            item.submit(pPoseStack, collector, light, OverlayTexture.NO_OVERLAY, outline);
            pPoseStack.popPose();
        };
    }

}
