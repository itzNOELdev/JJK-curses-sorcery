package radon.jujutsu_kaisen.client.render.entity.sorcerer;

import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.layer.builtin.BlockAndItemGeoLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.layer.HeianSukunaEyesLayer;
import radon.jujutsu_kaisen.client.layer.HeianSukunaMouthLayer;
import radon.jujutsu_kaisen.client.render.entity.HeadTrackingGeoEntityRenderer;
import radon.jujutsu_kaisen.entity.sorcerer.HeianSukunaEntity;

import java.util.ArrayList;
import java.util.List;

public class HeianSukunaRenderer extends HeadTrackingGeoEntityRenderer<HeianSukunaEntity> {
    private static final String LEFT_HAND = "left_hand_1";
    private static final String RIGHT_HAND = "right_hand_1";
    private static final DataTicket<Hands> HANDS = DataTicket.create("jujutsu_kaisen:heian_hand_items", Hands.class);

    private record Hands(String mainBone, boolean mainBlocking, boolean offBlocking) {
    }

    public HeianSukunaRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "heian_sukuna")));

        this.withRenderLayer(new HeianSukunaEyesLayer(this));
        this.withRenderLayer(new BlockAndItemGeoLayer<HeianSukunaEntity, Void, EntityRenderState>(context, this) {
            @Override
            protected List<RenderData> getRelevantBones(HeianSukunaEntity entity, Void related, EntityRenderState state, float partialTick) {
                String mainBone = entity.isLeftHanded() ? LEFT_HAND : RIGHT_HAND;
                String offBone = entity.isLeftHanded() ? RIGHT_HAND : LEFT_HAND;
                ItemStack main = entity.getMainHandItem();
                ItemStack off = entity.getOffhandItem();
                state.addGeckolibData(HANDS, new Hands(mainBone, main.has(DataComponents.BLOCKS_ATTACKS), off.has(DataComponents.BLOCKS_ATTACKS)));

                List<RenderData> items = new ArrayList<>(2);
                this.addItem(items, entity, main, mainBone);
                this.addItem(items, entity, off, offBone);
                return items;
            }

            private void addItem(List<RenderData> items, HeianSukunaEntity entity, ItemStack stack, String bone) {
                if (stack.isEmpty()) return;

                ItemStackRenderState item = new ItemStackRenderState();
                ItemDisplayContext display = ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
                this.itemModelResolver.updateForLiving(item, stack, display, entity);
                items.add(RenderData.item(bone, display, item));
            }

            @Override
            public void addRenderData(HeianSukunaEntity entity, Void related, EntityRenderState state, float partialTick) {
                state.addGeckolibData(CONTENTS, this.getRelevantBones(entity, related, state, partialTick));
            }

            @Override
            protected void submitItemStackRender(PoseStack poses, GeoBone bone, ItemStackRenderState item, ItemDisplayContext display,
                                                 EntityRenderState state, SubmitNodeCollector collector, int light) {
                Hands hands = state.getGeckolibData(HANDS);
                boolean main = bone.name().equals(hands.mainBone());
                poses.pushPose();
                poses.rotate(Axis.XP.rotationDegrees(-90.0F));
                if (main && hands.mainBlocking()) {
                    poses.translate(0.0F, 0.125F, -0.25F);
                } else if (!main && hands.offBlocking()) {
                    poses.translate(0.0F, 0.125F, 0.25F);
                    poses.rotate(Axis.YP.rotationDegrees(180.0F));
                }

                super.submitItemStackRender(poses, bone, item, display, state, collector, light);
                poses.popPose();
            }
        });
        this.withRenderLayer(new HeianSukunaMouthLayer(this));
    }
}
