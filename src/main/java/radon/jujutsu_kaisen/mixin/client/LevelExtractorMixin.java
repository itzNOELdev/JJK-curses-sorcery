package radon.jujutsu_kaisen.mixin.client;


import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.entity.PartEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import radon.jujutsu_kaisen.entity.JJKPartEntity;

import java.util.Iterator;

@Mixin(LevelExtractor.class)
public class LevelExtractorMixin {
    @Redirect(method = "extractVisibleEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;entitiesForRendering()Ljava/lang/Iterable;"))
    public Iterable<Entity> entitiesForRendering(ClientLevel instance) {
        Iterable<Entity> iter = instance.entitiesForRendering();
        return () -> new Iterator<>() {
            private final Iterator<Entity> base = iter.iterator();
            private PartEntity<?>[] pendingParts;
            private int partIndex;

            private void advanceToNextPart() {
                if (this.pendingParts == null) return;
                while (this.partIndex < this.pendingParts.length) {
                    if (this.pendingParts[this.partIndex] instanceof JJKPartEntity<?>) {
                        return;
                    }
                    this.partIndex++;
                }
                this.pendingParts = null;
                this.partIndex = 0;
            }

            @Override
            public boolean hasNext() {
                this.advanceToNextPart();
                return this.pendingParts != null || this.base.hasNext();
            }

            @Override
            public Entity next() {
                this.advanceToNextPart();
                if (this.pendingParts != null) {
                    return this.pendingParts[this.partIndex++];
                }
                Entity entity = this.base.next();
                if (entity.isMultipartEntity()) {
                    PartEntity<?>[] parts = entity.getParts();
                    if (parts != null && parts.length > 0) {
                        this.pendingParts = parts;
                        this.partIndex = 0;
                    }
                }
                return entity;
            }
        };
    }
}
