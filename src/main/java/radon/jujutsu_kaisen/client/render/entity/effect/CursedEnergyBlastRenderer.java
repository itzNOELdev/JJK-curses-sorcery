package radon.jujutsu_kaisen.client.render.entity.effect;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import radon.jujutsu_kaisen.client.render.entity.EffectRenderer;
import net.minecraft.util.ARGB;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.JJKRenderTypes;
import radon.jujutsu_kaisen.client.model.entity.effect.CursedEnergyBlastModel;
import radon.jujutsu_kaisen.client.particle.ParticleColors;
import radon.jujutsu_kaisen.entity.effect.CursedEnergyBlastEntity;

public class CursedEnergyBlastRenderer extends EffectRenderer<CursedEnergyBlastEntity> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/entity/cursed_energy_blast.png");

    private final CursedEnergyBlastModel model;

    public CursedEnergyBlastRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);

        this.model = new CursedEnergyBlastModel(pContext.bakeLayer(CursedEnergyBlastModel.LAYER));
    }

    @Override
    protected Effect extractEffect(CursedEnergyBlastEntity entity, State state, float partialTick) {
        if (!(entity.getOwner() instanceof LivingEntity owner)) return null;

        Vector3f color = ParticleColors.getCursedEnergyColor(owner);
        float age = entity.getTime() + partialTick;
        float fraction = age / CursedEnergyBlastEntity.DURATION;
        float opacity = (float) Math.max((1.0F - Math.pow(fraction, 4.0F)) * 0.4F, 0.00001F);
        float yaw = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
        int tint = ARGB.colorFromFloat(opacity, color.x, color.y, color.z);
        int light = state.lightCoords;

        return (poses, collector, camera) -> {
            poses.pushPose();
            poses.rotate(Axis.YP.rotationDegrees(yaw));
            collector.submitModel(this.model, age, poses, JJKRenderTypes.energy(TEXTURE), light,
                    OverlayTexture.NO_OVERLAY, tint, null, 0);
            poses.popPose();
        };
    }

    @Override
    protected int getBlockLightLevel(@NotNull CursedEnergyBlastEntity pEntity, @NotNull BlockPos pPos) {
        return 15;
    }

}
