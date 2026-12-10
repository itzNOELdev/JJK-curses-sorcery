package radon.jujutsu_kaisen.mixin.common;

import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import radon.jujutsu_kaisen.JujutsuKaisen;

@Mixin(TagValueInput.class)
public abstract class TagValueInputMixin {
    @Shadow @Final private CompoundTag input;

    @Inject(method = "rawChildOrEmpty", at = @At("HEAD"), cancellable = true)
    private void jjk$convertLegacyCleaved(String key, CallbackInfoReturnable<ValueInput> callback) {
        if ((JujutsuKaisen.MOD_ID + ":cleaved").equals(key) && this.input.get(key) instanceof ByteTag oldValue) {
            CompoundTag wrapped = new CompoundTag();
            wrapped.putBoolean("value", oldValue.value() != 0);
            callback.setReturnValue(TagValueInput.create(ProblemReporter.DISCARDING, RegistryAccess.EMPTY, wrapped));
        }
    }
}
