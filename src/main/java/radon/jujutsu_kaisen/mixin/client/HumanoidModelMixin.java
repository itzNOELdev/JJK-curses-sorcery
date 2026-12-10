package radon.jujutsu_kaisen.mixin.client;


import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import radon.jujutsu_kaisen.client.visual.overlay.PerfectBodyOverlay;

@Mixin(HumanoidModel.class)
public class HumanoidModelMixin {
    @Shadow
    @Final
    public ModelPart leftArm;

    @Shadow
    @Final
    public ModelPart rightArm;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void jjk$posePerfectBodyArms(HumanoidRenderState state, CallbackInfo ci) {
        if (!Boolean.TRUE.equals(state.getRenderData(PerfectBodyOverlay.PERFECT_BODY))) return;

        if (state.rightArmPose == HumanoidModel.ArmPose.EMPTY || state.rightArmPose == HumanoidModel.ArmPose.ITEM) {
            this.rightArm.xRot += this.rightArm.xRot * 0.5F - (Mth.PI * 0.1F);
            this.rightArm.zRot -= this.rightArm.zRot * 0.5F - (Mth.PI * 0.1F);
        }
        if (state.leftArmPose == HumanoidModel.ArmPose.EMPTY || state.leftArmPose == HumanoidModel.ArmPose.ITEM) {
            this.leftArm.xRot += this.leftArm.xRot * 0.5F - (Mth.PI * 0.1F);
            this.leftArm.zRot += this.leftArm.zRot * 0.5F - (Mth.PI * 0.1F);
        }
    }
}
