package radon.jujutsu_kaisen.mixin.client;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import radon.jujutsu_kaisen.client.JJKPartEntityRenderDispatcher;
import radon.jujutsu_kaisen.entity.JJKPartEntity;
import radon.jujutsu_kaisen.client.render.entity.sorcerer.SkinRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import radon.jujutsu_kaisen.entity.IUnculledEntity;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(method = "affectedByCulling", at = @At("HEAD"), cancellable = true)
    private void jjk$includeExtendedEffects(Entity entity, CallbackInfoReturnable<Boolean> callback) {
        if (entity instanceof IUnculledEntity) {
            callback.setReturnValue(false);
        }
    }

    @Inject(method = "createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;",
            at = @At("RETURN"))
    private void jjk$rememberRenderer(Entity entity, float partialTick, CallbackInfoReturnable<EntityRenderState> callback) {
        if (entity instanceof JJKPartEntity<?> || (Object) this instanceof SkinRenderer<?, ?>) {
            EntityRenderer<?, ?> renderer = (EntityRenderer<?, ?>) (Object) this;
            callback.getReturnValue().setRenderData(JJKPartEntityRenderDispatcher.RENDERER_OVERRIDE, renderer);
        }
    }
}
