package radon.jujutsu_kaisen.mixin.common;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.config.ConfigHolder;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Mixin(value = ServerLifecycleHooks.class, remap = false)
public abstract class ServerLifecycleHooksMixin {
    @Inject(method = "handleServerAboutToStart", at = @At("HEAD"))
    private static void jjk$migrateWorldConfig(MinecraftServer server, CallbackInfo callback) {
        // NeoForge resolves world overrides before posting ServerAboutToStartEvent.
        Path world = server.getWorldPath(LevelResource.ROOT);
        Path legacy = world.resolve("serverconfig").resolve(ConfigHolder.SERVER_FILE_NAME);
        Path synced = world.resolve("syncedconfig").resolve(ConfigHolder.SERVER_FILE_NAME);
        if (Files.exists(synced) || Files.notExists(legacy)) return;

        try {
            Files.createDirectories(synced.getParent());
            Path temporary = Files.createTempFile(synced.getParent(), "jjk-server-", ".tmp");
            try {
                Files.copy(legacy, temporary, StandardCopyOption.REPLACE_EXISTING);
                Files.move(temporary, synced);
                JujutsuKaisen.LOGGER.info("Migrated JJK world config from {} to {}", legacy, synced);
            } catch (FileAlreadyExistsException ignored) {
                // The world already has an override.
            } finally {
                Files.deleteIfExists(temporary);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not migrate JJK world config " + legacy, e);
        }
    }
}
