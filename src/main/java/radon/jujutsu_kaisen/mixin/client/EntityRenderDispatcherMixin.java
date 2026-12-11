package radon.jujutsu_kaisen.mixin.client;


import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import radon.jujutsu_kaisen.client.JJKPartEntityRenderDispatcher;
import radon.jujutsu_kaisen.effect.registry.JJKEffects;
import radon.jujutsu_kaisen.entity.JJKPartEntity;
import radon.jujutsu_kaisen.entity.effect.ProjectionFrameEntity;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin<E extends Entity> {
    @Inject(method = "getRenderer(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/client/renderer/entity/EntityRenderer;", at = @At("HEAD"), cancellable = true)
    public void getRenderer(Entity pEntity, CallbackInfoReturnable<EntityRenderer<?, ?>> cir) {
        if (pEntity instanceof JJKPartEntity<?>) {
            cir.setReturnValue(JJKPartEntityRenderDispatcher.lookup(pEntity.getType()));
        }
    }

    // A part entity reports its parent's type, so submit would look up the parent's renderer. Tag the state with the part
    // renderer here, for every renderer: GeckoLib renderers override createRenderState(Entity, float) without calling super.
    @Inject(method = "extractEntity", at = @At("RETURN"))
    private void jjk$rememberPartRenderer(Entity entity, float partialTicks, CallbackInfoReturnable<EntityRenderState> callback) {
        if (entity instanceof JJKPartEntity<?>) {
            callback.getReturnValue().setRenderData(JJKPartEntityRenderDispatcher.RENDERER_OVERRIDE,
                    JJKPartEntityRenderDispatcher.lookup(entity.getType()));
        }
    }

    @Inject(method = "getRenderer(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;)Lnet/minecraft/client/renderer/entity/EntityRenderer;",
            at = @At("HEAD"), cancellable = true)
    private void jjk$getPartRenderer(EntityRenderState state, CallbackInfoReturnable<EntityRenderer<?, ?>> callback) {
        EntityRenderer<?, ?> renderer = state.getRenderData(JJKPartEntityRenderDispatcher.RENDERER_OVERRIDE);
        if (renderer != null) {
            callback.setReturnValue(renderer);
        }
    }

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    public void shouldRender(E pEntity, Frustum pFrustum, double pCamX, double pCamY, double pCamZ, float partialTick, CallbackInfoReturnable<Boolean> cir) {
        if (pEntity instanceof LivingEntity living) {
            if (living.hasEffect(JJKEffects.INVISIBILITY) || ProjectionFrameEntity.isVictimClientSide(living)) {
                cir.setReturnValue(false);
            }
        }
    }
}
