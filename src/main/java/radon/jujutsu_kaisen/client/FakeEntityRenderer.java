package radon.jujutsu_kaisen.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class FakeEntityRenderer {
    private final Entity entity;
    private final EntityRenderState frozen;
    private Float yaw;
    private float pitch;

    public FakeEntityRenderer(Entity entity) {
        this.entity = entity;
        this.frozen = dispatcher().extractEntity(entity, 1.0F);
    }

    public void setFullRotation(float yaw, float pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
    }

    private static EntityRenderDispatcher dispatcher() {
        return Minecraft.getInstance().getEntityRenderDispatcher();
    }

    public Snapshot extract(float partialTick) {
        EntityRenderDispatcher dispatcher = dispatcher();
        EntityRenderState state = dispatcher.extractEntity(this.entity, partialTick);
        state.ageInTicks = (int) this.frozen.ageInTicks + partialTick;
        state.isInvisible = false;
        state.outlineColor = 0;
        state.nameTag = null;
        state.shadowPieces.clear();
        state.displayFireAnimation = false;
        if (state instanceof LivingEntityRenderState current && this.frozen instanceof LivingEntityRenderState original) {
            current.isInvisibleToPlayer = false;
            current.hasRedOverlay = false;
            current.deathTime = 0;
            current.bodyRot = this.yaw != null ? this.yaw : original.bodyRot;
            current.yRot = this.yaw != null ? 0.0F : original.yRot;
            current.xRot = this.yaw != null ? this.pitch : original.xRot;
            current.isBaby = original.isBaby;
            current.ageScale = original.ageScale;
            current.walkAnimationPos = original.walkAnimationPos;
            current.walkAnimationSpeed = Mth.clamp(original.walkAnimationSpeed, 0.0F, 1.0F);
            if (current instanceof ArmedEntityRenderState armed && original instanceof ArmedEntityRenderState originalArmed) {
                armed.swingAnimation = originalArmed.swingAnimation;
                armed.currentSwing = originalArmed.currentSwing;
            }
            if (current instanceof HumanoidRenderState humanoid && original instanceof HumanoidRenderState originalHumanoid) {
                humanoid.isCrouching = originalHumanoid.isCrouching;
            }
        }
        return new Snapshot(dispatcher, state);
    }

    public record Snapshot(EntityRenderDispatcher dispatcher, EntityRenderState state) {
        public void submit(PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
            this.dispatcher.getRenderer(this.state).submit(this.state, poses, collector, camera);
        }

        public void submitFaded(PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera, double x, double y, double z, float alpha) {
            poses.pushPose();
            var offset = this.dispatcher.getRenderer(this.state).getRenderOffset(this.state);
            poses.translate(x - camera.pos.x + offset.x, y - camera.pos.y + offset.y, z - camera.pos.z + offset.z);
            EntityGeometry.submitFaded(this, poses, collector, camera, alpha);
            poses.popPose();
        }

    }
}
