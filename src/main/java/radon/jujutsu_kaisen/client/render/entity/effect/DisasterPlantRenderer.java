package radon.jujutsu_kaisen.client.render.entity.effect;


import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.entity.effect.DisasterPlantEntity;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;

import java.util.List;

public class DisasterPlantRenderer extends GeoEntityRenderer<DisasterPlantEntity, EntityRenderState> {
    private static final DataTicket<PlantPose> PLANT = DataTicket.create("jujutsu_kaisen:disaster_plant_pose", PlantPose.class);

    private record PlantPose(float yaw, float pitch, int buds) {
    }

    public DisasterPlantRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new DefaultedEntityGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "disaster_plant")));
    }

    @Override
    public void addRenderData(DisasterPlantEntity entity, Void related, EntityRenderState state, float partialTick) {
        super.addRenderData(entity, related, state, partialTick);
        state.addGeckolibData(PLANT, new PlantPose(Mth.lerp(partialTick, entity.yRotO, entity.getYRot()),
                Mth.lerp(partialTick, entity.xRotO, entity.getXRot()), entity.getBudCount()));
    }

    @Override
    public void preRenderPass(RenderPassInfo<EntityRenderState> pass, SubmitNodeCollector collector) {
        super.preRenderPass(pass, collector);
        PlantPose plant = pass.renderState().getGeckolibData(PLANT);
        pass.poseStack().rotate(Axis.YN.rotationDegrees(plant.yaw()));
        pass.poseStack().rotate(Axis.XP.rotationDegrees(plant.pitch()));
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<EntityRenderState> pass, BoneSnapshots bones) {
        super.adjustModelBonesForRender(pass, bones);
        PlantPose plant = pass.renderState().getGeckolibData(PLANT);
        pass.model().getBone("cursed_buds").ifPresent(parent -> {
            GeoBone[] buds = parent.children();
            for (int index = 0; index < Math.min(buds.length, DisasterPlantEntity.DEFAULT_BUD_COUNT); index++) {
                boolean hidden = index < DisasterPlantEntity.DEFAULT_BUD_COUNT - plant.buds();
                bones.get(buds[index]).skipRender(hidden).skipChildrenRender(hidden);
            }
        });
    }
}
