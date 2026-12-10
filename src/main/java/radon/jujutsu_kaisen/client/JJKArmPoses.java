package radon.jujutsu_kaisen.client;

import net.minecraft.client.model.HumanoidModel;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;

public final class JJKArmPoses {
    public static final EnumProxy<HumanoidModel.ArmPose> GUN = new EnumProxy<>(
            HumanoidModel.ArmPose.class, true, true, (IArmPoseTransformer) (model, entity, arm) -> {
                model.leftArm.yRot = 0.8F + model.head.yRot;
                model.rightArm.yRot = model.head.yRot;
                model.leftArm.xRot = (-(float) Math.PI / 2.0F) + model.head.xRot + 0.1F;
                model.rightArm.xRot = -1.5F + model.head.xRot;
            });

    private JJKArmPoses() {
    }
}
